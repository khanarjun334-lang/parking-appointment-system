package com.niit.hcw.service.strategy.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hcw.entity.Role;
import com.niit.hcw.entity.User;
import com.niit.hcw.entity.UserRole;
import com.niit.hcw.exception.BusinessException;
import com.niit.hcw.mapper.RoleMapper;
import com.niit.hcw.mapper.UserMapper;
import com.niit.hcw.mapper.UserRoleMapper;
import com.niit.hcw.service.consumer.SmsService;
import com.niit.hcw.service.strategy.LoginStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class MobileLoginStrategy implements LoginStrategy {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;
    private final SmsService smsService;

    @Override
    public String getType() {
        return "mobile";
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long login(User params) {
        String mobile = params.getMobile();
        String code = params.getCode();

        if (mobile == null || mobile.isEmpty()) {
            throw new BusinessException("手机号不能为空");
        }
        if (code == null || code.isEmpty()) {
            throw new BusinessException("验证码不能为空");
        }

        // 1. 校验验证码 (Redis校验)
        if (!smsService.verifyCode(mobile, code)) {
            throw new BusinessException("验证码错误或已过期");
        }

        // 2. 查找用户
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getMobile, mobile));

        if (user == null) {
            // 3. 自动注册
            user = new User();
            user.setMobile(mobile);
            user.setUsername("mb_" + mobile); // 自动生成用户名
            user.setNickname("用户" + mobile.substring(mobile.length() - 4));
            user.setStatus(1);
            userMapper.insert(user);

            // 4. 分配默认角色 (user)
            Role defaultRole = roleMapper.selectOne(new LambdaQueryWrapper<Role>().eq(Role::getCode, "user"));
            if (defaultRole != null) {
                UserRole userRole = new UserRole();
                userRole.setUserId(user.getId());
                userRole.setRoleId(defaultRole.getId());
                userRoleMapper.insert(userRole);
            }
        } else {
            // 检查状态
             if (user.getStatus() != 1) {
                throw new BusinessException("账号已被禁用");
            }
             
             // 检查角色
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
        }

        return user.getId();
    }
}
