package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.niit.hcw.common.FullEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("reservations")
public class Reservation extends FullEntity {
    private String orderNo;
    private Long userId;
    private Long lotId;
    private Long spaceId;
    private String vehiclePlate;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
    
    private String status; // PENDING, PAID, active, completed, cancelled, timeout
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal payAmount;
    private String payChannel;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payTime;
    
    private String cancelReason;
    
    /**
     * 是否已分账：0-未分账，1-已分账
     * Requirements: 5.4, 5.5
     */
    private Integer settled;
    
    /**
     * 关联分账记录ID
     * Requirements: 5.4, 5.5
     */
    private Long settlementId;

    /**
     * 实际入场时间
     * Requirements: 2.2
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime actualEntryTime;

    /**
     * 实际出场时间
     * Requirements: 2.2
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime actualExitTime;

    /**
     * 退款金额（提前离场）
     * Requirements: 3.1
     */
    private BigDecimal refundAmount;

    /**
     * 补缴金额（超时）
     * Requirements: 4.1
     */
    private BigDecimal surchargeAmount;

    /**
     * 最终结算金额
     * Requirements: 2.2, 3.1, 4.1
     */
    private BigDecimal finalAmount;

    @Version
    private Integer version;
}
