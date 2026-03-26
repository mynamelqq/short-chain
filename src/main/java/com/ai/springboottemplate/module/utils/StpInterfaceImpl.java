package com.ai.springboottemplate.module.utils;

import cn.dev33.satoken.stp.StpInterface;
import com.ai.springboottemplate.module.domain.User;
import com.ai.springboottemplate.module.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 自定义权限加载接口实现。
 */
@Component
public class StpInterfaceImpl implements StpInterface {

    @Resource
    private UserService userService;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        User currentUser = getCurrentUser(loginId);
        if (currentUser == null) {
            return Collections.emptyList();
        }

        if (isAdmin(currentUser)) {
            return List.of("*");
        }

        List<String> permissions = new ArrayList<>();
        permissions.add("short-link:create");
        permissions.add("short-link:read");
        permissions.add("short-link:update");
        permissions.add("group:read");
        return permissions;
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        User currentUser = getCurrentUser(loginId);
        if (currentUser == null) {
            return Collections.emptyList();
        }
        return isAdmin(currentUser) ? List.of("admin") : List.of("user");
    }

    private User getCurrentUser(Object loginId) {
        Long userId = parseLoginId(loginId);
        if (userId == null) {
            return null;
        }
        return userService.getById(userId);
    }

    private Long parseLoginId(Object loginId) {
        if (loginId == null) {
            return null;
        }
        try {
            return Long.valueOf(String.valueOf(loginId));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private boolean isAdmin(User user) {
        return user.getUsername() != null && "admin".equalsIgnoreCase(user.getUsername());
    }
}
