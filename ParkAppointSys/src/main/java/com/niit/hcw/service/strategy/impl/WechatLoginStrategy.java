package com.niit.hcw.service.strategy.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hcw.entity.Role;
import com.niit.hcw.entity.User;
import com.niit.hcw.entity.UserRole;
import com.niit.hcw.exception.BusinessException;
import com.niit.hcw.mapper.RoleMapper;
import com.niit.hcw.mapper.UserMapper;
import com.niit.hcw.mapper.UserRoleMapper;
import com.niit.hcw.service.strategy.LoginStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class WechatLoginStrategy implements LoginStrategy {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;

    @Value("${wx.miniapp.appid}")
    private String appid;

    @Value("${wx.miniapp.secret}")
    private String secret;

    @Override
    public String getType() {
        return "wechat";
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long login(User params) {
        String code = params.getCode(); // 前端传来的临时登录凭证 code
        String openid;

        if (StrUtil.isNotBlank(code)) {
            // 调用微信 API 获取 openid
            String url = "https://api.weixin.qq.com/sns/jscode2session?appid=" + appid +
                    "&secret=" + secret + "&js_code=" + code + "&grant_type=authorization_code";
            
            String response = HttpUtil.get(url);
            log.info("微信登录响应: {}", response);
            
            JSONObject jsonObject = JSONUtil.parseObj(response);
            if (jsonObject.containsKey("errcode") && jsonObject.getInt("errcode") != 0) {
                throw new BusinessException("微信登录失败: " + jsonObject.getStr("errmsg"));
            }
            openid = jsonObject.getStr("openid");
        } else if (StrUtil.isNotBlank(params.getOpenid())) {
             // 兼容直接传 openid 的测试场景 (开发阶段)
             openid = params.getOpenid();
        } else {
            throw new BusinessException("缺少 code 或 openid");
        }

        // 2. 查找用户
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getOpenid, openid));

        if (user == null) {
            // 3. 自动注册
            user = new User();
            user.setOpenid(openid);
            user.setUsername("wx_" + System.currentTimeMillis()); // 随机生成用户名
            user.setNickname("微信用户" + openid.substring(openid.length() - 4));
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
        }

        return user.getId();
    }
}
