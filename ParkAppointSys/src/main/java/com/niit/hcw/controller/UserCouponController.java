package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import cn.dev33.satoken.stp.StpUtil;
import com.niit.hcw.common.Result;

@RestController
@Tag(name = "UserCouponController-用户优惠券接口", description = "用户领取与使用优惠券管理")
@RequestMapping("/user-coupons")
public class UserCouponController extends BaseController<UserCouponService, UserCoupon> {
    @PostMapping("/claim")
    @Operation(summary = "领取优惠券", description = "根据模板ID领取优惠券")
    public Result<UserCoupon> claim(@RequestParam Long couponId) {
        Long userId = StpUtil.getLoginIdAsLong();
        UserCoupon uc = service.claim(userId, couponId);
        return Result.success(uc);
    }

    @GetMapping("/my")
    @Operation(summary = "我的优惠券", description = "查询当前用户的优惠券")
    public Result<java.util.List<UserCoupon>> my() {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(service.my(userId));
    }
}
