package com.niit.hcw.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 核销结果VO
 * Requirements: 1.1, 1.2, 1.3, 2.1, 2.2, 2.3
 */
@Data
public class VerificationResultVO {
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 核销类型: entry / exit
     */
    private String verificationType;
    
    /**
     * 核销状态: success / failed
     */
    private String status;
    
    /**
     * 消息
     */
    private String message;
    
    /**
     * 核销时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime verifyTime;
    
    /**
     * 原订单金额
     */
    private BigDecimal originalAmount;
    
    /**
     * 退款金额（提前离场）
     */
    private BigDecimal refundAmount;
    
    /**
     * 补缴金额（超时）
     */
    private BigDecimal surchargeAmount;
    
    /**
     * 最终金额
     */
    private BigDecimal finalAmount;
    
    /**
     * 余额是否充足
     */
    private Boolean balanceSufficient;
    
    /**
     * 用户当前余额
     */
    private BigDecimal userBalance;
    
    /**
     * 需要充值金额（余额不足时）
     */
    private BigDecimal rechargeRequired;
    
    /**
     * 车牌号
     */
    private String vehiclePlate;
    
    /**
     * 停车场名称
     */
    private String lotName;
    
    /**
     * 车位编号
     */
    private String spaceCode;
    
    /**
     * 预约开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reservedStartTime;
    
    /**
     * 预约结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reservedEndTime;
    
    /**
     * 实际入场时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime actualEntryTime;
    
    /**
     * 实际出场时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime actualExitTime;
}
