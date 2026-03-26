package com.ai.springboottemplate.module.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ai.springboottemplate.module.domain.SaTokenSession;
import com.ai.springboottemplate.module.service.SaTokenSessionService;
import com.ai.springboottemplate.module.mapper.SaTokenSessionMapper;
import org.springframework.stereotype.Service;

/**
* @author efrew
* @description 针对表【sa_token_session(Sa-Token会话表)】的数据库操作Service实现
* @createDate 2026-03-26 14:56:21
*/
@Service
public class SaTokenSessionServiceImpl extends ServiceImpl<SaTokenSessionMapper, SaTokenSession>
    implements SaTokenSessionService{

}




