package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.niit.hcw.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 分账明细实体
 * Requirements: 5.4, 5.5 - 每日自动分账功能
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("settlement_items")
public class SettlementItem extends BaseEntity {
    
    /**
     * 分账记录ID
     */
    private Long settlementId;
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 停车场ID
     */
    private Long lotId;
    
    /**
     * 支付金额
     */
    private BigDecimal payAmount;
    
    /**
     * 平台服务费
     */
    private BigDecimal platformFee;
    
    /**
     * 运营商所得
     */
    private BigDecimal operatorAmount;
}
