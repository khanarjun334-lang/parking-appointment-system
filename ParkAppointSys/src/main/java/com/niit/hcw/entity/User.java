package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.niit.hcw.common.FullEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("users")
public class User extends FullEntity {
    private String openid;
    
    @javax.validation.constraints.NotBlank(message = "用户名不能为空", groups = {RegisterGroup.class, LoginGroup.class})
    private String username; 
    
    @javax.validation.constraints.NotBlank(message = "密码不能为空", groups = {RegisterGroup.class, LoginGroup.class})
    private String password; 
    
    private String mobile;
    private String nickname;
    private String avatarUrl;
    private BigDecimal balance;
    private Integer score;
    private Integer status;
    
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String code; // 验证码(登录用)
    
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String registrationCode; // 注册码(用于区分角色)
    
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private java.util.List<Role> roles;

    private Long operatorId;

    public interface RegisterGroup {}
    public interface LoginGroup {}
}
