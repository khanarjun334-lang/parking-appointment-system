package com.niit.hcw.service.strategy;

import com.niit.hcw.entity.User;

public interface LoginStrategy {
    /**
     * 支持的登录类型
     */
    String getType();

    /**
     * 执行登录逻辑
     * @param user 用户传递的参数
     * @return 登录成功的用户ID
     */
    Long login(User user);
}
