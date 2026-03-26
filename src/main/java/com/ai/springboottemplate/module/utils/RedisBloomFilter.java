package com.ai.springboottemplate.module.utils;

import org.springframework.stereotype.Component;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.Pipeline;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;

/**
 * 基于 Redis Bitmap 的布隆过滤器。
 */
@Component
public class RedisBloomFilter {

    public static final String RS_BF_NS = "rbf:";

    private final JedisPool jedisPool;

    private volatile int numApproxElements = 100_000;
    private volatile double fpp = 0.01D;
    private volatile int numHashFunctions = computeHashFunctionCount(computeBitmapLength(100_000, 0.01D), 100_000);
    private volatile int bitmapLength = computeBitmapLength(100_000, 0.01D);

    public RedisBloomFilter(JedisPool jedisPool) {
        this.jedisPool = jedisPool;
    }

    /**
     * 初始化布隆过滤器参数。
     *
     * @param numApproxElements 预估元素数量，必须 > 0
     * @param fpp 误判率，范围 (0, 1)
     */
    public synchronized RedisBloomFilter init(int numApproxElements, double fpp) {
        if (numApproxElements <= 0) {
            throw new IllegalArgumentException("numApproxElements must be > 0");
        }
        if (fpp <= 0 || fpp >= 1) {
            throw new IllegalArgumentException("fpp must be in (0, 1)");
        }

        int newBitmapLength = computeBitmapLength(numApproxElements, fpp);
        this.numApproxElements = numApproxElements;
        this.fpp = fpp;
        this.bitmapLength = newBitmapLength;
        this.numHashFunctions = computeHashFunctionCount(newBitmapLength, numApproxElements);
        return this;
    }

    private static int computeBitmapLength(int n, double p) {
        long m = Math.round(-n * Math.log(p) / (Math.log(2) * Math.log(2)));
        if (m <= 0) {
            return 1;
        }
        if (m > Integer.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int) m;
    }

    private static int computeHashFunctionCount(int bitmapLength, int numApproxElements) {
        int k = (int) Math.round((double) bitmapLength / numApproxElements * Math.log(2));
        return Math.max(1, k);
    }

    /**
     * 计算元素映射到 bitmap 的 bit 下标。
     */
    private long[] getBitIndices(String element) {
        byte[] digest = sha256(element);
        long hash1 = toLong(digest, 0);
        long hash2 = toLong(digest, 8);

        // 避免 hash2 为 0 导致所有下标相同
        if (hash2 == 0L) {
            hash2 = 0x9e3779b97f4a7c15L;
        }

        long[] indices = new long[numHashFunctions];
        long combinedHash = hash1;
        for (int i = 0; i < numHashFunctions; i++) {
            indices[i] = (combinedHash & Long.MAX_VALUE) % bitmapLength;
            combinedHash += hash2;
        }
        return indices;
    }

    private static byte[] sha256(String element) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            return messageDigest.digest(element.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    private static long toLong(byte[] bytes, int offset) {
        return ByteBuffer.wrap(bytes, offset, Long.BYTES).getLong();
    }

    /**
     * 插入元素并设置过期时间。
     */
    public void insert(String key, String element, int expireSec) {
        validateInputs(key, element);
        String actualKey = RS_BF_NS + key;

        try (Jedis jedis = jedisPool.getResource(); Pipeline pipeline = jedis.pipelined()) {
            for (long index : getBitIndices(element)) {
                pipeline.setbit(actualKey, index, true);
            }
            pipeline.sync();
            if (expireSec > 0) {
                jedis.expire(actualKey, expireSec);
            }
        }
    }

    /**
     * 插入元素，不变更过期时间。
     */
    public void insert(String key, String element) {
        insert(key, element, -1);
    }

    /**
     * 判断元素是否可能存在。
     */
    public boolean mayExist(String key, String element) {
        validateInputs(key, element);
        String actualKey = RS_BF_NS + key;

        try (Jedis jedis = jedisPool.getResource(); Pipeline pipeline = jedis.pipelined()) {
            for (long index : getBitIndices(element)) {
                pipeline.getbit(actualKey, index);
            }
            return !pipeline.syncAndReturnAll().contains(Boolean.FALSE);
        }
    }

    public void clear(String key) {
        Objects.requireNonNull(key, "key must not be null");
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.del(RS_BF_NS + key);
        }
    }

    private void validateInputs(String key, String element) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("key must not be blank");
        }
        if (element == null || element.isBlank()) {
            throw new IllegalArgumentException("element must not be blank");
        }
    }

    @Override
    public String toString() {
        return "RedisBloomFilter{" +
                "numApproxElements=" + numApproxElements +
                ", fpp=" + fpp +
                ", numHashFunctions=" + numHashFunctions +
                ", bitmapLength=" + bitmapLength +
                '}';
    }
}
