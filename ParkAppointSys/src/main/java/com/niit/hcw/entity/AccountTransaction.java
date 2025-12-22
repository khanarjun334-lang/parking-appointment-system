package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.niit.hcw.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 账户交易流水实体
 * 记录所有账户的资金变动，包括用户支付、分账转出、分账转入、退款等
 * Requirements: 4.2, 4.3
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("account_transactions")
public class AccountTransaction extends BaseEntity {

    /**
     * 账户类型：platform(平台账户) 或 operator(运营商账户)
     */
    private String accountType;

    /**
     * 账户ID
     * 当 accountType='platform' 时，固定为1
     * 当 accountType='operator' 时，为 operator_account.id
     */
    private Long accountId;

    /**
     * 交易类型：
     * - user_payment: 用户支付（平台账户入账）
     * - settlement_out: 分账转出（平台账户出账）
     * - settlement_in: 分账转入（运营商账户入账）
     * - refund: 退款
     */
    private String transType;

    /**
     * 交易金额
     */
    private BigDecimal amount;

    /**
     * 交易后余额
     */
    private BigDecimal balanceAfter;

    /**
     * 关联订单号
     */
    private String orderNo;

    /**
     * 关联分账记录ID
     */
    private Long settlementId;

    /**
     * 备注
     */
    private String remark;
}
