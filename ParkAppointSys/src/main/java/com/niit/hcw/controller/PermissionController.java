package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.common.Result;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "PermissionController-权限接口", description = "系统权限码管理")
@RequestMapping("/permissions")
public class PermissionController extends BaseController<PermissionService, Permission> {
    @Override
    @GetMapping("/page")
    @SaCheckPermission("permission:page")
    @Operation(summary = "分页查询", description = "权限码分页列表")
    public Result<IPage<Permission>> page(
            @RequestParam(defaultValue = "1") @Parameter(description = "当前页码") Integer current,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") Integer size) {
        String code = null;
        String name = null;
        org.springframework.web.context.request.ServletRequestAttributes attrs = (org.springframework.web.context.request.ServletRequestAttributes) org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            javax.servlet.http.HttpServletRequest request = attrs.getRequest();
            code = request.getParameter("code");
            name = request.getParameter("name");
        }
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Permission> qw = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        if (code != null && !code.trim().isEmpty()) {
            qw.like(Permission::getCode, code.trim());
        }
        if (name != null && !name.trim().isEmpty()) {
            qw.like(Permission::getName, name.trim());
        }
        return Result.success(service.page(new Page<>(current, size), qw));
    }

    @Override
    @PostMapping
    @SaCheckPermission("permission:create")
    @Operation(summary = "新增权限码", description = "创建权限码")
    public Result<Boolean> save(@RequestBody Permission entity) {
        return Result.success(service.save(entity));
    }

    @Override
    @PutMapping
    @SaCheckPermission("permission:update")
    @Operation(summary = "更新权限码", description = "更新权限码信息")
    public Result<Boolean> update(@RequestBody Permission entity) {
        return Result.success(service.updateById(entity));
    }

    @Override
    @DeleteMapping("/{id}")
    @SaCheckPermission("permission:delete")
    @Operation(summary = "删除权限码", description = "根据ID删除权限码")
    public Result<Boolean> remove(@PathVariable Long id) {
        return Result.success(service.removeById(id));
    }

    @Override
    @GetMapping("/{id}")
    @SaCheckPermission("permission:get")
    @Operation(summary = "查询权限码", description = "根据ID查询权限码")
    public Result<Permission> get(@PathVariable Long id) {
        return Result.success(service.getById(id));
    }

    @Override
    @GetMapping("/list")
    @SaCheckPermission("permission:list")
    @Operation(summary = "权限码列表", description = "查询全部权限码列表")
    public Result<java.util.List<Permission>> list() {
        return Result.success(service.list());
    }
}
