package com.ai.springboottemplate.module.auth.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ai.springboottemplate.common.api.ApiResponse;
import com.ai.springboottemplate.module.auth.dto.CurrentUserResponse;
import com.ai.springboottemplate.module.auth.dto.LoginRequest;
import com.ai.springboottemplate.module.auth.dto.LoginResponse;
import com.ai.springboottemplate.module.auth.dto.RegisterRequest;
import com.ai.springboottemplate.module.auth.service.AuthService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Resource
    private AuthService authService;

    @PostMapping("/register")
    public ApiResponse<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ApiResponse.successMessage("Register successful");
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request));
    }

    @SaCheckLogin
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        authService.logout();
        return ApiResponse.successMessage("退出登录成功");
    }

    @SaCheckLogin
    @GetMapping("/current")
    public ApiResponse<CurrentUserResponse> currentUser() {
        return ApiResponse.success(authService.currentUser());
    }
}
