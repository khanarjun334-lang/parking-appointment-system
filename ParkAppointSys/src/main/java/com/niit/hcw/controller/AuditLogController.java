package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.common.Result;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
@Tag(name = "AuditLogController-审计日志接口", description = "审计日志记录管理")
@RequestMapping("/audit-logs")
public class AuditLogController extends BaseController<AuditLogService, AuditLog> {
    @Override
    @GetMapping("/page")
    @Operation(summary = "分页查询", description = "支持按操作人、动作、对象、IP模糊/精确搜索")
    public Result<IPage<AuditLog>> page(
            @RequestParam(defaultValue = "1") @Parameter(description = "当前页码") Integer current,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") Integer size) {
        String operatorIdStr = null;
        String action = null;
        String target = null;
        String ipAddress = null;
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            operatorIdStr = request.getParameter("operatorId");
            action = request.getParameter("action");
            target = request.getParameter("target");
            ipAddress = request.getParameter("ipAddress");
        }
        LambdaQueryWrapper<AuditLog> qw = new LambdaQueryWrapper<>();
        if (operatorIdStr != null && !operatorIdStr.trim().isEmpty()) {
            try {
                Long operatorId = Long.parseLong(operatorIdStr.trim());
                qw.eq(AuditLog::getOperatorId, operatorId);
            } catch (NumberFormatException ignored) {}
        }
        if (action != null && !action.trim().isEmpty()) {
            qw.like(AuditLog::getAction, action.trim());
        }
        if (target != null && !target.trim().isEmpty()) {
            qw.like(AuditLog::getTarget, target.trim());
        }
        if (ipAddress != null && !ipAddress.trim().isEmpty()) {
            qw.like(AuditLog::getIpAddress, ipAddress.trim());
        }
        IPage<AuditLog> page = service.page(new Page<>(current, size), qw);
        return Result.success(page);
    }
}
