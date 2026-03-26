package com.ai.springboottemplate.module.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class CreateShortChainResponse {
    private String shortCode;
    private String shortUrl;
    private String longUrl;
}