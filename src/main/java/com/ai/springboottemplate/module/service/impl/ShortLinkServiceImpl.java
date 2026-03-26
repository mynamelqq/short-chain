package com.ai.springboottemplate.module.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ai.springboottemplate.module.domain.ShortLink;
import com.ai.springboottemplate.module.service.ShortLinkService;
import com.ai.springboottemplate.module.mapper.ShortLinkMapper;
import org.springframework.stereotype.Service;

/**
* @author efrew
* @description 针对表【short_link(短链主表)】的数据库操作Service实现
* @createDate 2026-03-26 14:56:21
*/
@Service
public class ShortLinkServiceImpl extends ServiceImpl<ShortLinkMapper, ShortLink>
    implements ShortLinkService{

}




