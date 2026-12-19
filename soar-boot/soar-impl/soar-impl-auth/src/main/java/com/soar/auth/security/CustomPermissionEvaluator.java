package com.soar.auth.security;

import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.io.Serializable;

@Component
public class CustomPermissionEvaluator implements PermissionEvaluator {
    @Override
    public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
        // 实现权限检查逻辑，比如：判断当前用户是否对 targetDomainObject 有指定的 permission 权限
        // 示例：仅当用户角色包含特定权限时返回 true
        if (authentication == null || permission == null) {
            return false;
        }

        // 根据需求实现具体的权限判断逻辑
        // 例如，可以判断当前用户是否是资源的所有者，或是否具有某种角色
        return true; // 具体实现需替换此处
    }

    @Override
    public boolean hasPermission(Authentication authentication, Serializable targetId, String targetType, Object permission) {
        // 使用 targetId 和 targetType 检查权限的逻辑
        return true; // 具体实现需替换此处
    }
}
