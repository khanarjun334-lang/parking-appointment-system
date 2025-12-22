package com.niit.hcw.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.niit.hcw.entity.*;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface CouponMapper extends BaseMapper<Coupon> {
    
    /**
     * 原子递增优惠券已领取数量
     * 使用乐观锁方式，只有当 claimed_count < total_count 或 total_count = -1 时才更新
     * 
     * Requirements: 2.2, 2.6 - 优惠券库存原子性
     * 
     * @param couponId 优惠券ID
     * @return 更新的行数，0表示库存不足或优惠券不存在
     */
    @Update("UPDATE coupons SET claimed_count = claimed_count + 1 " +
            "WHERE id = #{couponId} " +
            "AND (total_count = -1 OR claimed_count < total_count)")
    int incrementClaimedCount(@Param("couponId") Long couponId);
}
