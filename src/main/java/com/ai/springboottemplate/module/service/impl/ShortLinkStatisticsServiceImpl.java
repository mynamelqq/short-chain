package com.ai.springboottemplate.module.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ai.springboottemplate.module.domain.ShortLinkStatistics;
import com.ai.springboottemplate.module.service.ShortLinkStatisticsService;
import com.ai.springboottemplate.module.mapper.ShortLinkStatisticsMapper;
import org.springframework.stereotype.Service;

/**
* @author efrew
* @description 针对表【short_link_statistics(短链访问统计表)】的数据库操作Service实现
* @createDate 2026-03-26 14:56:21
*/
@Service
public class ShortLinkStatisticsServiceImpl extends ServiceImpl<ShortLinkStatisticsMapper, ShortLinkStatistics>
    implements ShortLinkStatisticsService{

}




