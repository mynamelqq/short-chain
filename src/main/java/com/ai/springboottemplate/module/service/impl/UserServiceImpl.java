package com.ai.springboottemplate.module.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ai.springboottemplate.module.domain.User;
import com.ai.springboottemplate.module.service.UserService;
import com.ai.springboottemplate.module.mapper.UserMapper;
import org.springframework.stereotype.Service;

/**
* @author efrew
* @description 针对表【user(用户表)】的数据库操作Service实现
* @createDate 2026-03-26 14:56:21
*/
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
    implements UserService{

}




