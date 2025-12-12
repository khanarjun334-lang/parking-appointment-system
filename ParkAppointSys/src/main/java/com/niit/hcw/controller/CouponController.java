package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "CouponController-优惠券接口", description = "优惠券发放与使用管理")
@RequestMapping("/coupons")
public class CouponController extends BaseController<CouponService, Coupon> {}
