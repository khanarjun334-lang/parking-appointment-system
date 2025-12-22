package com.niit.hcw.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.niit.hcw.common.BaseController;
import com.niit.hcw.common.Result;
import com.niit.hcw.dto.UserCouponVO;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.math.BigDecimal;
import java.util.List;

/**
 * 用户优惠券接口
 * 
 * Requirements: 3.1
 * - 用户查询可用优惠券列表（传入 lotId 和 orderAmount）
 * - 用户查询我的优惠券列表（返回 VO）
 */
@RestController
@Tag(name = "UserCouponController-用户优惠券接口", description = "用户领取与使用优惠券管理")
@RequestMapping("/user-coupons")
public class UserCouponController extends BaseController<UserCouponService, UserCoupon> {
    
    @Autowired
    private CouponService couponService;
    
    /**
     * 领取优惠券
     * 
     * Requirements: 2.2, 2.3, 2.4, 2.5, 2.6
     * 
     * @param couponId 优惠券模板ID
     * @return 用户优惠券记录
     */
    @PostMapping("/claim")
    @Operation(summary = "领取优惠券", description = "根据模板ID领取优惠券")
    public Result<UserCoupon> claim(@RequestParam Long couponId) {
        Long userId = StpUtil.getLoginIdAsLong();
        UserCoupon uc = service.claim(userId, couponId);
        return Result.success(uc);
    }

    /**
     * 我的优惠券列表
     * 
     * @return 用户优惠券列表（基础信息）
     */
    @GetMapping("/my")
    @Operation(summary = "我的优惠券", description = "查询当前用户的优惠券")
    public Result<List<UserCoupon>> my() {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(service.my(userId));
    }
    
    /**
     * 我的优惠券列表（详细信息）
     * 
     * 返回包含优惠券模板详情的 VO 列表
     * 
     * @return 用户优惠券 VO 列表
     */
    @GetMapping("/my/detail")
    @Operation(summary = "我的优惠券（详细）", description = "查询当前用户的优惠券，包含优惠券模板详情")
    public Result<List<UserCouponVO>> myDetail() {
        Long userId = StpUtil.getLoginIdAsLong();
        // 使用 getApplicableCoupons 方法，传入 null 的 lotId 和 0 的 orderAmount 来获取所有优惠券
        List<UserCouponVO> coupons = couponService.getApplicableCoupons(userId, null, BigDecimal.ZERO);
        return Result.success(coupons);
    }
    
    /**
     * 获取可用优惠券列表
     * 
     * Requirements: 3.1
     * - 返回用户可用于指定停车场和订单金额的优惠券
     * - 包含是否可用及不可用原因
     * 
     * @param lotId 停车场ID
     * @param orderAmount 订单金额
     * @return 可用优惠券列表（包含是否可用及原因）
     */
    @GetMapping("/applicable")
    @Operation(summary = "可用优惠券列表", description = "查询当前用户可用于指定停车场和订单金额的优惠券")
    public Result<List<UserCouponVO>> getApplicableCoupons(
            @RequestParam @Parameter(description = "停车场ID") Long lotId,
            @RequestParam @Parameter(description = "订单金额") BigDecimal orderAmount) {
        Long userId = StpUtil.getLoginIdAsLong();
        List<UserCouponVO> coupons = couponService.getApplicableCoupons(userId, lotId, orderAmount);
        return Result.success(coupons);
    }
}
