package com.ai.springboottemplate.module.utils;

import cn.dev33.satoken.stp.StpUtil;
import com.ai.springboottemplate.module.domain.ShortLink;
import com.ai.springboottemplate.module.service.ShortLinkService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.PostConstruct;
import net.openhft.hashing.LongHashFunction;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Objects;

@Component
public class GenerateShortChain {

    private static final String BLOOM_KEY = "short_link_code";
    private static final int BLOOM_EXPECTED_ELEMENTS = 1_000_000;
    private static final double BLOOM_FPP = 0.01D;
    private static final int MAX_GENERATE_RETRY = 32;
    private static final int SHORT_CODE_LENGTH = 8;

    private final RedisBloomFilter redisBloomFilter;
    private final ShortLinkService shortLinkService;

    public GenerateShortChain(RedisBloomFilter redisBloomFilter, ShortLinkService shortLinkService) {
        this.redisBloomFilter = redisBloomFilter;
        this.shortLinkService = shortLinkService;
    }

    @PostConstruct
    public void initBloomFilter() {
        redisBloomFilter.init(BLOOM_EXPECTED_ELEMENTS, BLOOM_FPP);
    }

    public ShortLink createShortLink(String longUrl, String title, String domain) {
        String normalizedUrl = validateAndNormalize(longUrl);
        String shortCode = generateAvailableCode(normalizedUrl);
        Date now = new Date();

        ShortLink entity = new ShortLink();
        entity.setShortCode(shortCode);
        entity.setUserId(StpUtil.getLoginIdAsLong());
        entity.setLongUrl(normalizedUrl);
        entity.setTitle((title == null || title.isBlank()) ? normalizedUrl : title.trim());
        entity.setDomain(domain == null ? "" : domain.trim());
        entity.setType(1);
        entity.setStatus(1);
        entity.setClickCount(0L);
        entity.setUniqueVisitorCount(0L);
        entity.setIsDeleted(0);
        entity.setCreateTime(now);
        entity.setUpdateTime(now);

        boolean saved = shortLinkService.save(entity);
        if (!saved) {
            throw new IllegalStateException("Failed to save short link");
        }
        redisBloomFilter.insert(BLOOM_KEY, shortCode);
        return entity;
    }

    private String validateAndNormalize(String longUrl) {
        if (longUrl == null || longUrl.isBlank()) {
            throw new IllegalArgumentException("longUrl must not be blank");
        }
        String candidate = longUrl.trim();
        if (!candidate.startsWith("http://") && !candidate.startsWith("https://")) {
            throw new IllegalArgumentException("longUrl must start with http:// or https://");
        }
        return candidate;
    }

    private String generateAvailableCode(String longUrl) {
        for (int salt = 0; salt < MAX_GENERATE_RETRY; salt++) {
            String candidate = buildShortCode(longUrl, salt);
            boolean maybeExists = redisBloomFilter.mayExist(BLOOM_KEY, candidate);
            if (maybeExists && existsInDb(candidate)) {
                continue;
            }
            if (!maybeExists && existsInDb(candidate)) {
                redisBloomFilter.insert(BLOOM_KEY, candidate);
                continue;
            }
            return candidate;
        }
        throw new IllegalStateException("Failed to generate unique short code after retries");
    }

    private boolean existsInDb(String shortCode) {
        Long count = shortLinkService.count(new LambdaQueryWrapper<ShortLink>()
                .eq(ShortLink::getShortCode, shortCode)
                .eq(ShortLink::getIsDeleted, 0));
        return Objects.requireNonNullElse(count, 0L) > 0;
    }

    private String buildShortCode(String longUrl, int salt) {
        LongHashFunction murmur3 = LongHashFunction.murmur_3();
        long hash = murmur3.hashChars(longUrl + "#" + salt);
        String base62 = Base62Converter.toBase62(hash);
        if (base62.isEmpty()) {
            base62 = "A";
        }
        if (base62.length() >= SHORT_CODE_LENGTH) {
            return base62.substring(0, SHORT_CODE_LENGTH);
        }
        StringBuilder padded = new StringBuilder(base62);
        while (padded.length() < SHORT_CODE_LENGTH) {
            padded.insert(0, 'A');
        }
        return padded.toString();
    }
}