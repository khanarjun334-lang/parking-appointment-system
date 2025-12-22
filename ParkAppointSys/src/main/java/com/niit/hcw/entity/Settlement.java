package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.niit.hcw.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 分账记录实体
 * Requirements: 5.4, 5.5 - 每日自动分账功能
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("settlements")
public class Settlement extends BaseEntity {
    
    /**
     * 分账单号
     */
    private String settlementNo;
    
    /**
     * 运营商ID
     */
    private Long operatorId;
    
    /**
     * 结算日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate settleDate;
    
    /**
     * 订单数量
     */
    private Integer orderCount;
    
    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;
    
    /**
     * 平台服务费
     */
    private BigDecimal platformFee;
    
    /**
     * 运营商所得
     */
    private BigDecimal operatorAmount;
    
    /**
     * 状态：pending-待处理, completed-已完成, failed-失败
     */
    private String status;
    
    /**
     * 失败原因
     */
    private String failReason;
    
    /**
     * 完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completedAt;
}
