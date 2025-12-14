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
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import javax.servlet.http.HttpServletRequest;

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

    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "清除当前登录会话的Token")
    public Result<Void> logout() {
        StpUtil.logout();
        return Result.success();
    }

    @PostMapping("/{userId}/roles/{roleId}")
    @SaCheckPermission("user:assign:role")
    @Operation(summary = "分配角色", description = "为用户追加一个角色")
    public Result<Void> assignRole(@PathVariable @Parameter(description = "用户ID") Long userId,
                                   @PathVariable @Parameter(description = "角色ID") Long roleId) {
        service.assignRole(userId, roleId);
        return Result.success();
    }

    @Override
    @GetMapping("/page")
    @Operation(summary = "分页查询", description = "支持按用户名、手机号、状态搜索")
    public Result<IPage<User>> page(
            @RequestParam(defaultValue = "1") @Parameter(description = "当前页码") Integer current,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") Integer size) {
        String username = null;
        String mobile = null;
        String statusStr = null;
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            username = request.getParameter("username");
            mobile = request.getParameter("mobile");
            statusStr = request.getParameter("status");
        }
        LambdaQueryWrapper<User> qw = new LambdaQueryWrapper<>();
        if (username != null && !username.trim().isEmpty()) {
            qw.like(User::getUsername, username.trim());
        }
        if (mobile != null && !mobile.trim().isEmpty()) {
            qw.like(User::getMobile, mobile.trim());
        }
        if (statusStr != null && !statusStr.trim().isEmpty()) {
            try {
                Integer status = Integer.parseInt(statusStr.trim());
                qw.eq(User::getStatus, status);
            } catch (NumberFormatException ignored) {}
        }
        IPage<User> page = service.page(new Page<>(current, size), qw);
        return Result.success(page);
    }
}
