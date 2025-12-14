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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import javax.servlet.http.HttpServletRequest;

@RestController
@Tag(name = "RoleController-角色接口", description = "系统角色管理")
@RequestMapping("/roles")
public class RoleController extends BaseController<RoleService, Role> {
    @Override
    @GetMapping("/page")
    @Operation(summary = "分页查询", description = "支持按编码、名称模糊搜索")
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
        return Result.success(page);
    }
}
