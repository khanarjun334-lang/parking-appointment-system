package com.niit.hcw.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hcw.dto.UserCouponVO;
import com.niit.hcw.entity.*;

import java.math.BigDecimal;
import java.util.List;

public interface CouponService extends IService<Coupon> {
    
    /**
     * 创建优惠券（区分平台级和运营商级）
     * 
     * Requirements: 1.1, 1.2, 1.3
     * - 平台管理员创建的优惠券 scope='platform', operator_id=null
     * - 运营商创建的优惠券 scope='operator', operator_id=当前运营商ID
     * - 运营商只能创建自己的优惠券
     * 
     * @param operatorId 运营商ID，null表示平台管理员
     * @param coupon 优惠券信息
     * @return 创建的优惠券
     */
    Coupon createCoupon(Long operatorId, Coupon coupon);
    
    /**
     * 获取用户可领取的优惠券列表
     * 
     * Requirements: 1.4, 2.1
     * - 返回所有平台级优惠券
     * - 返回指定停车场对应运营商的优惠券
     * 
     * @param userId 用户ID
     * @param lotId 停车场ID（可选，用于过滤运营商级优惠券）
     * @return 可领取的优惠券列表
     */
    List<Coupon> getClaimableCoupons(Long userId, Long lotId);
    
    /**
     * 获取用户可用于指定停车场的优惠券
     * 
     * Requirements: 3.1, 3.2, 3.3
     * - 校验有效期
     * - 校验最低消费
     * - 校验作用域（平台级或匹配的运营商级）
     * 
     * @param userId 用户ID
     * @param lotId 停车场ID
     * @param orderAmount 订单金额
     * @return 可用优惠券列表（包含是否可用及原因）
     */
    List<UserCouponVO> getApplicableCoupons(Long userId, Long lotId, BigDecimal orderAmount);
}
