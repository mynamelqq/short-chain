package com.ai.springboottemplate.module.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ai.springboottemplate.module.domain.ShortLinkAccessLog;
import com.ai.springboottemplate.module.service.ShortLinkAccessLogService;
import com.ai.springboottemplate.module.mapper.ShortLinkAccessLogMapper;
import org.springframework.stereotype.Service;

/**
* @author efrew
* @description 针对表【short_link_access_log(短链访问记录表)】的数据库操作Service实现
* @createDate 2026-03-26 14:56:21
*/
@Service
public class ShortLinkAccessLogServiceImpl extends ServiceImpl<ShortLinkAccessLogMapper, ShortLinkAccessLog>
    implements ShortLinkAccessLogService{

}




