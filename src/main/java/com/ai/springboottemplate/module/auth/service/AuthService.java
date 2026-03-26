package com.ai.springboottemplate.module.auth.service;

import com.ai.springboottemplate.module.auth.dto.CurrentUserResponse;
import com.ai.springboottemplate.module.auth.dto.LoginRequest;
import com.ai.springboottemplate.module.auth.dto.LoginResponse;
import com.ai.springboottemplate.module.auth.dto.RegisterRequest;

public interface AuthService {

    void register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    void logout();

    CurrentUserResponse currentUser();
}
