package com.niit.hcw.service.strategy.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hcw.common.ResultCode;
import com.niit.hcw.entity.Role;
import com.niit.hcw.entity.User;
import com.niit.hcw.entity.UserRole;
import com.niit.hcw.exception.BusinessException;
import com.niit.hcw.mapper.RoleMapper;
import com.niit.hcw.mapper.UserMapper;
import com.niit.hcw.mapper.UserRoleMapper;
import com.niit.hcw.service.strategy.LoginStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PasswordLoginStrategy implements LoginStrategy {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public String getType() {
        return "password";
    }

    @Override
    public Long login(User params) {
        // 1. 根据用户名查询用户
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, params.getUsername()));

        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 2. 校验密码
        if (!passwordEncoder.matches(params.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.USER_PASSWORD_ERROR);
        }

        // 3. 校验状态
        if (user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用");
        }
        
        // 检查是否有角色，如果没有则分配默认用户角色
        Long roleCount = userRoleMapper.selectCount(new LambdaQueryWrapper<UserRole>()
                .eq(UserRole::getUserId, user.getId()));
        if (roleCount == 0) {
             Role defaultRole = roleMapper.selectOne(new LambdaQueryWrapper<Role>().eq(Role::getCode, "user"));
             if (defaultRole != null) {
                UserRole userRole = new UserRole();
                userRole.setUserId(user.getId());
                userRole.setRoleId(defaultRole.getId());
                userRoleMapper.insert(userRole);
             }
        }

        return user.getId();
    }
}
