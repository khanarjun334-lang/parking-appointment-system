package com.niit.hcw.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hcw.entity.*;
import java.util.List;

public interface UserCouponService extends IService<UserCoupon> {
    UserCoupon claim(Long userId, Long couponId);
    List<UserCoupon> my(Long userId);
}
