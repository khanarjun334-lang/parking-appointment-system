package com.niit.hcw.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hcw.entity.Reservation;
import com.niit.hcw.dto.ReservationCreateRequest;
import com.niit.hcw.dto.FeeEstimateVO;

import java.time.LocalDateTime;

public interface ReservationService extends IService<Reservation> {
    Reservation placeOrder(Long userId, ReservationCreateRequest req);
    Boolean cancel(Long userId, String orderNo, String reason);
    
    /**
     * 预估停车费用
     * @param lotId 停车场ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param userCouponId 用户优惠券ID（可选）
     * @param userId 用户ID（用于验证优惠券归属）
     * @return 费用预估详情
     */
    FeeEstimateVO estimateFee(Long lotId, LocalDateTime startTime, LocalDateTime endTime, Long userCouponId, Long userId);
}
