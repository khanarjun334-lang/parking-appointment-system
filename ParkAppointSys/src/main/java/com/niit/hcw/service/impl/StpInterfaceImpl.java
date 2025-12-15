package com.niit.hcw.service.impl;

import cn.dev33.satoken.stp.StpInterface;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hcw.entity.Permission;
import com.niit.hcw.entity.Role;
import com.niit.hcw.entity.UserRole;
import com.niit.hcw.entity.RolePermission;
import com.niit.hcw.mapper.PermissionMapper;
import com.niit.hcw.mapper.RoleMapper;
import com.niit.hcw.mapper.UserRoleMapper;
import com.niit.hcw.mapper.RolePermissionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 自定义权限验证接口扩展
 */
@Component
@RequiredArgsConstructor
public class StpInterfaceImpl implements StpInterface {

    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final PermissionMapper permissionMapper;

    /**
     * 返回一个账号所拥有的权限码集合 
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        // 1. 获取用户拥有的角色ID列表
        List<UserRole> userRoles = userRoleMapper.selectList(new LambdaQueryWrapper<UserRole>()
                .eq(UserRole::getUserId, Long.parseLong(loginId.toString())));
        
        if (userRoles.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Long> roleIds = userRoles.stream().map(UserRole::getRoleId).collect(Collectors.toList());

        // 管理员角色拥有全部权限
        List<Role> roles = roleMapper.selectBatchIds(roleIds);
        boolean isAdmin = roles.stream().anyMatch(r -> "admin".equalsIgnoreCase(r.getCode()));
        if (isAdmin) {
            List<Permission> all = permissionMapper.selectList(null);
            java.util.LinkedHashSet<String> set = new java.util.LinkedHashSet<>();
            for (Permission p : all) {
                String c = p.getCode();
                set.add(c);
                int idx = c.indexOf(':');
                if (idx >= 0) {
                    set.add(c.replace(":", ""));
                }
            }
            // 兜底：确保关键接口权限码存在
            set.add("role:page");
            set.add("role:create");
            set.add("role:update");
            set.add("role:delete");
            set.add("role:get");
            set.add("role:list");
            set.add("role:assign:permission");
            set.add("permission:page");
            set.add("permission:create");
            set.add("permission:update");
            set.add("permission:delete");
            set.add("permission:get");
            set.add("permission:list");
            set.add("user:role:list");
            set.add("user:assign:role");
            return new java.util.ArrayList<>(set);
        }

        // 2. 获取角色拥有的权限ID列表
        List<RolePermission> rolePermissions = rolePermissionMapper.selectList(new LambdaQueryWrapper<RolePermission>()
                .in(RolePermission::getRoleId, roleIds));
        
        if (rolePermissions.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> permissionIds = rolePermissions.stream().map(RolePermission::getPermissionId).collect(Collectors.toList());

        // 3. 获取权限码
        List<Permission> permissions = permissionMapper.selectBatchIds(permissionIds);
        java.util.LinkedHashSet<String> set = new java.util.LinkedHashSet<>();
        for (Permission p : permissions) {
            String c = p.getCode();
            set.add(c);
            int idx = c.indexOf(':');
            if (idx >= 0) {
                set.add(c.replace(":", ""));
            }
        }
        return new java.util.ArrayList<>(set);
    }

    /**
     * 返回一个账号所拥有的角色标识集合 (权限与角色可分开校验)
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        List<UserRole> userRoles = userRoleMapper.selectList(new LambdaQueryWrapper<UserRole>()
                .eq(UserRole::getUserId, Long.parseLong(loginId.toString())));
        
        if (userRoles.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Long> roleIds = userRoles.stream().map(UserRole::getRoleId).collect(Collectors.toList());
        List<Role> roles = roleMapper.selectBatchIds(roleIds);
        
        return roles.stream().map(Role::getCode).collect(Collectors.toList());
    }
}
