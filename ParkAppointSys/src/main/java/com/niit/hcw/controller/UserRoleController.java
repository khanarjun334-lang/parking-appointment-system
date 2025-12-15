package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.common.Result;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "UserRoleController-用户角色接口", description = "用户与角色关联管理")
@RequestMapping("/user-roles")
public class UserRoleController extends BaseController<UserRoleService, UserRole> {
    @GetMapping("/by-user/{userId}")
    @SaCheckPermission("user:role:list")
    @Operation(summary = "查询用户已绑定的角色ID", description = "返回指定用户的角色ID列表")
    public Result<java.util.List<Long>> listByUser(@PathVariable @Parameter(description = "用户ID") Long userId) {
        java.util.List<UserRole> list = service.list(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId));
        java.util.List<Long> ids = list.stream().map(UserRole::getRoleId).collect(java.util.stream.Collectors.toList());
        return Result.success(ids);
    }

    @PutMapping("/by-user/{userId}")
    @SaCheckPermission("user:assign:role")
    @Operation(summary = "为用户分配角色", description = "覆盖指定用户的角色ID集合")
    public Result<Boolean> assignToUser(@PathVariable @Parameter(description = "用户ID") Long userId,
                                        @RequestBody java.util.List<Long> roleIds) {
        service.remove(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId));
        if (roleIds != null && !roleIds.isEmpty()) {
            for (Long rid : roleIds) {
                UserRole ur = new UserRole();
                ur.setUserId(userId);
                ur.setRoleId(rid);
                service.save(ur);
            }
        }
        return Result.success(true);
    }
}
