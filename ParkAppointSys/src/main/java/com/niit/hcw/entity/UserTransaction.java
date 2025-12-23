package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.niit.hcw.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户交易记录实体
 * Requirements: 7.1, 7.2, 7.3
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_transactions")
public class UserTransaction extends BaseEntity {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 交易类型: recharge(充值), payment(支付), refund(退款), surcharge(补缴)
     * Requirements: 7.1
     */
    private String transType;

    /**
     * 交易金额
     * Requirements: 7.2
     */
    private BigDecimal amount;

    /**
     * 交易前余额
     * Requirements: 7.2
     */
    private BigDecimal balanceBefore;

    /**
     * 交易后余额
     * Requirements: 7.2
     */
    private BigDecimal balanceAfter;

    /**
     * 关联订单号（可选）
     * Requirements: 7.3
     */
    private String orderNo;

    /**
     * 支付渠道（充值时使用）: wechat, alipay
     */
    private String channel;

    /**
     * 外部交易号
     */
    private String transactionId;

    /**
     * 备注
     */
    private String remark;
}
