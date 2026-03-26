package com.ai.springboottemplate.module.auth.controller;

import com.ai.springboottemplate.module.domain.ShortLink;
import com.ai.springboottemplate.module.service.ShortLinkService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

@Controller

public class RedirectController {
    @Value("${app.short-chain.base-url:http://localhost:8080/s/}")
    private String shortChainBaseUrl;
    @Autowired
    private ShortLinkService shortLinkService;
    @GetMapping("/s/{shortLink}")
    public ModelAndView redirect(@PathVariable String shortLink) {
        ShortLink one = shortLinkService.getOne(new LambdaQueryWrapper<ShortLink>()
                .eq(ShortLink::getShortCode, shortLink));
        return new ModelAndView(new RedirectView(one.getLongUrl(),false));
    }
}
