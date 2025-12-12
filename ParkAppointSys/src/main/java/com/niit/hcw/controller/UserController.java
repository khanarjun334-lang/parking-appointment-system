package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.User;
import com.niit.hcw.service.UserService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.niit.hcw.common.Result;
import com.niit.hcw.common.ResultCode;
import com.niit.hcw.service.consumer.SmsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.niit.hcw.exception.BusinessException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "UserController-用户接口", description = "用户注册、登录、角色分配等功能")
@RequestMapping("/users")
public class UserController extends BaseController<UserService, User> {

    @Autowired
    private SmsService smsService;

    @PostMapping("/send-code")
    @Operation(summary = "发送短信验证码", description = "向指定手机号发送登录验证码")
    public Result<Void> sendCode(@RequestParam @Parameter(description = "手机号") String mobile) {
        smsService.sendCode(mobile);
        return Result.success();
    }

    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "用户名+密码注册，支持注册码分配角色")
    public Result<Void> register(@RequestBody @Validated(User.RegisterGroup.class) User user) {
        service.register(user);
        return Result.success();
    }

    @PostMapping("/login")
    @Operation(summary = "密码登录", description = "用户名+密码登录，返回 Sa-Token")
    public Result<String> login(@RequestBody @Validated(User.LoginGroup.class) User user) {
        String token = service.login(user, "password");
        return Result.success(token);
    }
    
    @PostMapping("/login/{type}")
    @Operation(summary = "多方式登录", description = "按类型进行登录：password/mobile/wechat")
    public Result<String> loginByType(@RequestBody User user, @PathVariable @Parameter(description = "登录类型") String type) {
        if ("password".equals(type)) {
            if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
                throw new BusinessException(ResultCode.VALIDATE_FAILED, "用户名不能为空");
            }
            if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
                throw new BusinessException(ResultCode.VALIDATE_FAILED, "密码不能为空");
            }
        }
        String token = service.login(user, type);
        return Result.success(token);
    }

    @PostMapping("/{userId}/roles/{roleId}")
    @SaCheckPermission("user:assign:role") // 需要有分配角色的权限
    @Operation(summary = "分配角色", description = "为用户追加一个角色")
    public Result<Void> assignRole(@PathVariable @Parameter(description = "用户ID") Long userId,
                                   @PathVariable @Parameter(description = "角色ID") Long roleId) {
        service.assignRole(userId, roleId);
        return Result.success();
    }
}
