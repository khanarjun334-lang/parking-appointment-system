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
@Tag(name = "RolePermissionController-角色权限接口", description = "角色与权限关联管理")
@RequestMapping("/role-permissions")
public class RolePermissionController extends BaseController<RolePermissionService, RolePermission> {
    @GetMapping("/by-role/{roleId}")
    @Operation(summary = "查询角色已绑定的权限ID", description = "返回指定角色的权限ID列表")
    public Result<java.util.List<Long>> listByRole(@PathVariable @Parameter(description = "角色ID") Long roleId) {
        java.util.List<RolePermission> list = service.list(new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, roleId));
        java.util.List<Long> ids = list.stream().map(RolePermission::getPermissionId).collect(java.util.stream.Collectors.toList());
        return Result.success(ids);
    }

    @PutMapping("/by-role/{roleId}")
    @SaCheckPermission("role:assign:permission")
    @Operation(summary = "为角色分配权限", description = "覆盖指定角色的权限ID集合")
    public Result<Boolean> assignToRole(@PathVariable @Parameter(description = "角色ID") Long roleId,
                                        @RequestBody java.util.List<Long> permissionIds) {
        service.remove(new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, roleId));
        if (permissionIds != null && !permissionIds.isEmpty()) {
            for (Long pid : permissionIds) {
                RolePermission rp = new RolePermission();
                rp.setRoleId(roleId);
                rp.setPermissionId(pid);
                service.save(rp);
            }
        }
        return Result.success(true);
    }
}
