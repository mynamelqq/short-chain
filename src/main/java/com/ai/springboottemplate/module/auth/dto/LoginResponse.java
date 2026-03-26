package com.ai.springboottemplate.module.auth.dto;

import cn.dev33.satoken.stp.SaTokenInfo;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {

    private Long userId;
    private String username;
    private String nickname;
    private SaTokenInfo saTokenInfo;
    private String role;
}
