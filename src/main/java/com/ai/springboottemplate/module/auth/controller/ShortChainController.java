package com.ai.springboottemplate.module.auth.controller;

import com.ai.springboottemplate.common.api.ApiResponse;
import com.ai.springboottemplate.module.auth.dto.CreateShortChainRequest;
import com.ai.springboottemplate.module.auth.dto.CreateShortChainResponse;
import com.ai.springboottemplate.module.domain.ShortLink;
import com.ai.springboottemplate.module.service.ShortLinkService;
import com.ai.springboottemplate.module.utils.GenerateShortChain;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

@RestController
@RequestMapping("/short-chain")
public class ShortChainController {

    private final GenerateShortChain generateShortChain;

    @Value("${app.short-chain.base-url:http://localhost:8080/s/}")
    private String shortChainBaseUrl;

    public ShortChainController(GenerateShortChain generateShortChain) {
        this.generateShortChain = generateShortChain;
    }

    @PostMapping("/generate")
    public ApiResponse<CreateShortChainResponse> generate(@Valid @RequestBody CreateShortChainRequest request) {
        ShortLink shortLink = generateShortChain.createShortLink(request.getLongUrl(), request.getTitle(), request.getDomain());

        CreateShortChainResponse response = CreateShortChainResponse.builder()
                .shortCode(shortLink.getShortCode())
                .shortUrl(buildShortUrl(shortLink.getShortCode()))
                .longUrl(shortLink.getLongUrl())
                .build();

        return ApiResponse.success(response);
    }

    private String buildShortUrl(String shortCode) {
        String base = shortChainBaseUrl == null ? "" : shortChainBaseUrl.trim();
        if (base.endsWith("/")) {
            return base + shortCode;
        }
        return base + "/" + shortCode;
    }
}