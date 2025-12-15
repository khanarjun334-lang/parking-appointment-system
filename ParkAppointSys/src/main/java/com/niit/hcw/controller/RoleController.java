package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.common.Result;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import com.niit.hcw.entity.RolePermission;
import com.niit.hcw.entity.Permission;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
@Tag(name = "RoleController-角色接口", description = "系统角色管理")
@RequestMapping("/roles")
public class RoleController extends BaseController<RoleService, Role> {
    @Autowired
    private RolePermissionService rolePermissionService;
    @Autowired
    private PermissionService permissionService;
    @Override
    @GetMapping("/page")
    @SaCheckPermission("role:page")
    @Operation(summary = "分页查询", description = "支持按编码、名称模糊搜索，并返回权限组")
    public Result<IPage<Role>> page(
            @RequestParam(defaultValue = "1") @Parameter(description = "当前页码") Integer current,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") Integer size) {
        String code = null;
        String name = null;
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            code = request.getParameter("code");
            name = request.getParameter("name");
        }
        LambdaQueryWrapper<Role> qw = new LambdaQueryWrapper<>();
        if (code != null && !code.trim().isEmpty()) {
            qw.like(Role::getCode, code.trim());
        }
        if (name != null && !name.trim().isEmpty()) {
            qw.like(Role::getName, name.trim());
        }
        IPage<Role> page = service.page(new Page<>(current, size), qw);
        List<Role> records = page.getRecords().stream().map(r -> {
            List<RolePermission> rps = rolePermissionService.list(new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, r.getId()));
            if (!rps.isEmpty()) {
                List<Long> pids = rps.stream().map(RolePermission::getPermissionId).collect(Collectors.toList());
                List<Permission> perms = permissionService.listByIds(pids);
                Set<String> groups = perms.stream().map(p -> {
                    String c = p.getCode();
                    int idx = c.indexOf(':');
                    return idx > 0 ? c.substring(0, idx) : c;
                }).collect(Collectors.toCollection(java.util.LinkedHashSet::new));
                r.setPermissionGroups(new java.util.ArrayList<>(groups));
            } else {
                r.setPermissionGroups(java.util.Collections.emptyList());
            }
            return r;
        }).collect(Collectors.toList());
        page.setRecords(records);
        return Result.success(page);
    }

    @Override
    @PostMapping
    @SaCheckPermission("role:create")
    @Operation(summary = "新增角色", description = "创建角色")
    public Result<Boolean> save(@RequestBody Role entity) {
        return Result.success(service.save(entity));
    }

    @Override
    @PutMapping
    @SaCheckPermission("role:update")
    @Operation(summary = "更新角色", description = "更新角色信息")
    public Result<Boolean> update(@RequestBody Role entity) {
        return Result.success(service.updateById(entity));
    }

    @Override
    @DeleteMapping("/{id}")
    @SaCheckPermission("role:delete")
    @Operation(summary = "删除角色", description = "根据ID删除角色")
    public Result<Boolean> remove(@PathVariable Long id) {
        return Result.success(service.removeById(id));
    }

    @Override
    @GetMapping("/{id}")
    @SaCheckPermission("role:get")
    @Operation(summary = "查询角色", description = "根据ID查询角色")
    public Result<Role> get(@PathVariable Long id) {
        return Result.success(service.getById(id));
    }

    @Override
    @GetMapping("/list")
    @SaCheckPermission("role:list")
    @Operation(summary = "角色列表", description = "查询全部角色列表")
    public Result<java.util.List<Role>> list() {
        return Result.success(service.list());
    }
}
