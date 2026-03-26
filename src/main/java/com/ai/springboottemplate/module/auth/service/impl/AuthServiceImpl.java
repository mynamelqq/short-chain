package com.ai.springboottemplate.module.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.ai.springboottemplate.common.api.ErrorCode;
import com.ai.springboottemplate.common.exception.BusinessException;
import com.ai.springboottemplate.module.auth.dto.CurrentUserResponse;
import com.ai.springboottemplate.module.auth.dto.LoginRequest;
import com.ai.springboottemplate.module.auth.dto.LoginResponse;
import com.ai.springboottemplate.module.auth.dto.RegisterRequest;
import com.ai.springboottemplate.module.auth.service.AuthService;
import com.ai.springboottemplate.module.domain.User;
import com.ai.springboottemplate.module.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AuthServiceImpl implements AuthService {

    private static final int USER_STATUS_DISABLED = 0;
    private static final int USER_STATUS_ENABLED = 1;

    @Resource
    private UserService userService;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void register(RegisterRequest request) {
        User existingUser = userService.lambdaQuery()
                .eq(User::getUsername, request.getUsername())
                .one();
        if (existingUser != null) {
            throw new BusinessException(ErrorCode.CONFLICT, "Username already exists");
        }

        if (StringUtils.hasText(request.getEmail())) {
            User existingEmailUser = userService.lambdaQuery()
                    .eq(User::getEmail, request.getEmail())
                    .one();
            if (existingEmailUser != null) {
                throw new BusinessException(ErrorCode.CONFLICT, "Email already exists");
            }
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(StringUtils.hasText(request.getNickname()) ? request.getNickname() : request.getUsername());
        user.setEmail(request.getEmail());
        user.setStatus(USER_STATUS_ENABLED);

        boolean saved = userService.save(user);
        if (!saved) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "Failed to register user");
        }
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userService.lambdaQuery()
                .eq(User::getUsername, request.getUsername())
                .one();

        if (user == null || !passwordMatches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "用户名或密码错误");
        }

        if (user.getStatus() != null && user.getStatus() == USER_STATUS_DISABLED) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "用户已被禁用");
        }

        StpUtil.login(user.getId());

        return LoginResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .saTokenInfo(StpUtil.getTokenInfo())
                .role(resolveRole(user))
                .build();
    }

    @Override
    public void logout() {
        if (StpUtil.isLogin()) {
            StpUtil.logout();
        }
    }

    @Override
    public CurrentUserResponse currentUser() {
        Object loginId = StpUtil.getLoginIdDefaultNull();
        if (loginId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "未登录");
        }

        User user = userService.getById(Long.valueOf(String.valueOf(loginId)));
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "用户不存在或登录已失效");
        }

        return CurrentUserResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .role(resolveRole(user))
                .build();
    }

    private boolean passwordMatches(String rawPassword, String storedPassword) {
        if (storedPassword == null) {
            return false;
        }
        if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$") || storedPassword.startsWith("$2y$")) {
            return passwordEncoder.matches(rawPassword, storedPassword);
        }
        return storedPassword.equals(rawPassword);
    }

    private String resolveRole(User user) {
        return user.getUsername() != null && "admin".equalsIgnoreCase(user.getUsername()) ? "admin" : "user";
    }
}
