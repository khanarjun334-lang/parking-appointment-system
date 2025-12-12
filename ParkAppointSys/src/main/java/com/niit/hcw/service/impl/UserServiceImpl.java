package com.niit.hcw.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hcw.entity.User;
import com.niit.hcw.mapper.UserMapper;
import com.niit.hcw.service.UserService;
import org.springframework.stereotype.Service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hcw.common.ResultCode;
import com.niit.hcw.entity.Role;
import com.niit.hcw.entity.UserRole;
import com.niit.hcw.exception.BusinessException;
import com.niit.hcw.mapper.RoleMapper;
import com.niit.hcw.mapper.UserRoleMapper;
import com.niit.hcw.service.strategy.LoginStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;
    private final List<LoginStrategy> loginStrategies;
    private Map<String, LoginStrategy> strategyMap;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(User user) {
        // 1. 检查用户名是否存在
        long count = this.count(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, user.getUsername()));
        if (count > 0) {
            throw new BusinessException(ResultCode.USER_EXIST);
        }

        // 2. 密码加密
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(1); 

        this.save(user);
        
        // 3. 根据注册码分配角色
        String roleCode = "user"; // 默认为普通用户
        if ("ADMIN888".equals(user.getRegistrationCode())) {
            roleCode = "admin";
        } else if ("OP666".equals(user.getRegistrationCode())) {
            roleCode = "operator";
        }
        
        Role role = roleMapper.selectOne(new LambdaQueryWrapper<Role>().eq(Role::getCode, roleCode));
        if (role != null) {
            UserRole userRole = new UserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(role.getId());
            userRoleMapper.insert(userRole);
        }
    }

    @Override
    public String login(User user, String type) {
        // 懒加载策略Map
        if (strategyMap == null) {
            strategyMap = loginStrategies.stream().collect(Collectors.toMap(LoginStrategy::getType, Function.identity()));
        }

        LoginStrategy strategy = strategyMap.get(type);
        if (strategy == null) {
            throw new BusinessException("不支持的登录方式: " + type);
        }

        // 执行特定策略的登录逻辑，获取用户ID
        Long userId = strategy.login(user);

        // 统一执行 Sa-Token 登录
        StpUtil.login(userId);
        return StpUtil.getTokenValue();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRole(Long userId, Long roleId) {
        // 简单实现：先删除原有角色，再添加新角色（假设一个用户只能有一个角色，或者根据需求调整）
        // 这里假设是追加角色
        
        // 检查是否已经有该角色
        Long count = userRoleMapper.selectCount(new LambdaQueryWrapper<UserRole>()
                .eq(UserRole::getUserId, userId)
                .eq(UserRole::getRoleId, roleId));
        
        if (count > 0) {
            return; // 已经拥有该角色
        }

        UserRole userRole = new UserRole();
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);
        userRoleMapper.insert(userRole);
    }
}
