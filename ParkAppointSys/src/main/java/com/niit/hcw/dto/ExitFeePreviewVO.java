package com.niit.hcw.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 出场费用预览VO
 * Requirements: 2.2, 3.1, 4.1
 */
@Data
public class ExitFeePreviewVO {
    
    /**
     * 订单号
     */
    private String orderNo;
    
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
     * 当前时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime currentTime;
    
    /**
     * 预约时长（分钟）
     */
    private Long reservedMinutes;
    
    /**
     * 实际时长（分钟）
     */
    private Long actualMinutes;
    
    /**
     * 差异时长（正=超时，负=提前）
     */
    private Long diffMinutes;
    
    /**
     * 原订单金额
     */
    private BigDecimal originalAmount;
    
    /**
     * 调整金额（正=补缴，负=退款）
     */
    private BigDecimal adjustAmount;
    
    /**
     * 最终金额
     */
    private BigDecimal finalAmount;
    
    /**
     * 用户当前余额
     */
    private BigDecimal userBalance;
    
    /**
     * 是否需要充值
     */
    private Boolean needRecharge;
    
    /**
     * 需要充值金额
     */
    private BigDecimal rechargeAmount;
    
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
     * 退款金额（提前离场时）
     */
    private BigDecimal refundAmount;
    
    /**
     * 补缴金额（超时时）
     */
    private BigDecimal surchargeAmount;
}
