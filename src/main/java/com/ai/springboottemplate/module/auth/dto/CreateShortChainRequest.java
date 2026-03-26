package com.ai.springboottemplate.module.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateShortChainRequest {

    @NotBlank(message = "longUrl must not be blank")
    private String longUrl;

    private String title;

    private String domain;
}