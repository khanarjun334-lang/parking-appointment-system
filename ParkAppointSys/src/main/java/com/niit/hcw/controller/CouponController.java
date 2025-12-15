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
@Tag(name = "CouponController-优惠券接口", description = "优惠券发放与使用管理")
@RequestMapping("/coupons")
public class CouponController extends BaseController<CouponService, Coupon> {
    @Override
    @GetMapping("/page")
    @Operation(summary = "分页查询", description = "支持按名称、类型、状态搜索")
    public Result<IPage<Coupon>> page(
            @RequestParam(defaultValue = "1") @Parameter(description = "当前页码") Integer current,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") Integer size) {
        String name = null;
        String type = null;
        String statusStr = null;
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            name = request.getParameter("name");
            type = request.getParameter("type");
            statusStr = request.getParameter("status");
        }
        LambdaQueryWrapper<Coupon> qw = new LambdaQueryWrapper<>();
        if (name != null && !name.trim().isEmpty()) {
            qw.like(Coupon::getName, name.trim());
        }
        if (type != null && !type.trim().isEmpty()) {
            qw.eq(Coupon::getType, type.trim());
        }
        if (statusStr != null && !statusStr.trim().isEmpty()) {
            try {
                Integer status = Integer.parseInt(statusStr.trim());
                qw.eq(Coupon::getStatus, status);
            } catch (NumberFormatException ignored) {}
        }
        IPage<Coupon> page = service.page(new Page<>(current, size), qw);
        return Result.success(page);
    }
}
