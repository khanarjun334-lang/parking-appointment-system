package com.niit.hcw.service;

import com.niit.hcw.dto.ExitFeePreviewVO;
import com.niit.hcw.dto.VerificationResultVO;
import com.niit.hcw.entity.Reservation;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 核销服务接口
 * Requirements: 1.1, 1.2, 1.3, 2.1, 2.2, 2.3, 3.1, 3.4, 4.1
 */
public interface VerificationService {

    /**
     * 入场核销
     * 
     * @param orderNo 订单号
     * @param operatorUserId 操作员用户ID
     * @return 核销结果
     * Requirements: 1.1, 1.2, 1.3
     */
    VerificationResultVO verifyEntry(String orderNo, Long operatorUserId);

    /**
     * 出场核销
     * 
     * @param orderNo 订单号
     * @param operatorUserId 操作员用户ID
     * @return 核销结果
     * Requirements: 2.1, 2.2, 2.3
     */
    VerificationResultVO verifyExit(String orderNo, Long operatorUserId);

    /**
     * 预览出场费用（不实际核销）
     * 
     * @param orderNo 订单号
     * @return 费用预览
     * Requirements: 2.2, 3.1, 4.1
     */
    ExitFeePreviewVO previewExitFee(String orderNo);

    /**
     * 计算提前离场退款金额
     * 
     * @param reservation 预约订单
     * @param actualExitTime 实际出场时间
     * @return 退款金额
     * Requirements: 3.1, 3.4
     */
    BigDecimal calculateRefund(Reservation reservation, LocalDateTime actualExitTime);

    /**
     * 计算超时补缴金额
     * 
     * @param reservation 预约订单
     * @param actualExitTime 实际出场时间
     * @return 补缴金额
     * Requirements: 4.1
     */
    BigDecimal calculateSurcharge(Reservation reservation, LocalDateTime actualExitTime);
}
