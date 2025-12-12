package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "UserCouponController-用户优惠券接口", description = "用户领取与使用优惠券管理")
@RequestMapping("/user-coupons")
public class UserCouponController extends BaseController<UserCouponService, UserCoupon> {}
