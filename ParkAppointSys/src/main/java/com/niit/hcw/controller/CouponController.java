package com.niit.hcw.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.niit.hcw.common.BaseController;
import com.niit.hcw.common.Result;
import com.niit.hcw.common.ResultCode;
import com.niit.hcw.entity.*;
import com.niit.hcw.exception.BusinessException;
import com.niit.hcw.service.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 优惠券接口
 * 
 * Requirements: 1.1, 1.2, 2.1
 * - 平台管理员创建平台级优惠券
 * - 运营商创建运营商级优惠券
 * - 用户查询可领取优惠券列表
 */
@RestController
@Tag(name = "CouponController-优惠券接口", description = "优惠券发放与使用管理")
@RequestMapping("/coupons")
public class CouponController extends BaseController<CouponService, Coupon> {
    
    @Autowired
    private UserService userService;
    
    /**
     * 创建优惠券（区分角色）
     * 
     * Requirements: 1.1, 1.2
     * - 平台管理员创建的优惠券 scope='platform', operator_id=null
     * - 运营商创建的优惠券 scope='operator', operator_id=当前运营商ID
     * 
     * @param coupon 优惠券信息
     * @return 创建的优惠券
     */
    @Override
    @PostMapping
    @Operation(summary = "创建优惠券", description = "平台管理员创建平台级优惠券，运营商创建运营商级优惠券")
    public Result<Boolean> save(@RequestBody Coupon coupon) {
        Long operatorId = null;
        
        // 判断当前用户角色
        if (StpUtil.hasRole("operator")) {
            // 运营商创建优惠券
            Long userId = StpUtil.getLoginIdAsLong();
            User user = userService.getById(userId);
            if (user == null || user.getOperatorId() == null) {
                throw new BusinessException(ResultCode.FAILED, "当前用户未关联运营商");
            }
            operatorId = user.getOperatorId();
        } else if (!StpUtil.hasRole("admin")) {
            // 非管理员和非运营商不能创建优惠券
            throw new BusinessException(ResultCode.FORBIDDEN, "无权限创建优惠券");
        }
        // admin 角色 operatorId 保持为 null，创建平台级优惠券
        
        Coupon created = service.createCoupon(operatorId, coupon);
        return Result.success(created != null);
    }
    
    /**
     * 获取可领取优惠券列表
     * 
     * Requirements: 1.4, 2.1
     * - 返回所有平台级优惠券
     * - 如果指定了停车场ID，还返回该停车场对应运营商的优惠券
     * 
     * @param lotId 停车场ID（可选）
     * @return 可领取的优惠券列表
     */
    @GetMapping("/claimable")
    @Operation(summary = "可领取优惠券列表", description = "查询当前用户可领取的优惠券，包括平台级和指定停车场的运营商级优惠券")
    public Result<List<Coupon>> getClaimableCoupons(
            @RequestParam(required = false) @Parameter(description = "停车场ID（可选）") Long lotId) {
        Long userId = StpUtil.getLoginIdAsLong();
        List<Coupon> coupons = service.getClaimableCoupons(userId, lotId);
        return Result.success(coupons);
    }
    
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
        
        // 运营商只能查看自己的优惠券和平台级优惠券
        if (StpUtil.hasRole("operator")) {
            Long userId = StpUtil.getLoginIdAsLong();
            User user = userService.getById(userId);
            if (user != null && user.getOperatorId() != null) {
                qw.and(w -> w
                    .eq(Coupon::getScope, "platform")
                    .or()
                    .eq(Coupon::getOperatorId, user.getOperatorId())
                );
            }
        }
        
        IPage<Coupon> page = service.page(new Page<>(current, size), qw);
        return Result.success(page);
    }
}
