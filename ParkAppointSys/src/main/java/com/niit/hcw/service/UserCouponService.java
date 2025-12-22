package com.niit.hcw.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hcw.dto.UserCouponVO;
import com.niit.hcw.entity.*;

import java.math.BigDecimal;
import java.util.List;

public interface UserCouponService extends IService<UserCoupon> {
    
    /**
     * 领取优惠券
     * Requirements: 2.2, 2.3, 2.4, 2.5, 2.6
     */
    UserCoupon claim(Long userId, Long couponId);
    
    /**
     * 获取用户优惠券列表
     */
    List<UserCoupon> my(Long userId);
    
    /**
     * 获取用户优惠券详细列表（包含优惠券模板信息）
     */
    List<UserCouponVO> myDetail(Long userId);
    
    /**
     * 使用优惠券
     * 
     * Requirements: 3.2, 3.3, 3.4, 3.5, 3.6, 3.7
     * 
     * @param userId 用户ID
     * @param userCouponId 用户优惠券ID
     * @param orderAmount 订单金额
     * @param orderNo 订单号
     * @return 折扣金额
     */
    BigDecimal useCoupon(Long userId, Long userCouponId, BigDecimal orderAmount, String orderNo);
    
    /**
     * 标记过期优惠券
     * 
     * Requirements: 7.1, 7.3
     * 
     * @return 标记的数量
     */
    int markExpiredCoupons();
}
