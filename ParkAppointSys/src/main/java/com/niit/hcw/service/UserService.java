package com.niit.hcw.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hcw.entity.User;

public interface UserService extends IService<User> {
    /**
     * 用户注册
     */
    void register(User user);

    /**
     * 用户登录 (策略模式)
     * @param user 用户参数
     * @param type 登录类型 (password, wechat, mobile)
     * @return token
     */
    String login(User user, String type);

    /**
     * 分配角色
     */
    void assignRole(Long userId, Long roleId);
}
