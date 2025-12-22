package com.niit.hcw.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 分账汇总视图
 * Requirements: 6.3 - 分账记录与查询
 */
@Data
public class SettlementSummaryVO {
    
    /**
     * 总金额
     */
    private BigDecimal totalAmount;
    
    /**
     * 平台服务费总计
     */
    private BigDecimal totalPlatformFee;
    
    /**
     * 运营商所得总计
     */
    private BigDecimal totalOperatorAmount;
    
    /**
     * 订单总数
     */
    private Integer orderCount;
    
    /**
     * 分账记录数
     */
    private Integer settlementCount;
}
