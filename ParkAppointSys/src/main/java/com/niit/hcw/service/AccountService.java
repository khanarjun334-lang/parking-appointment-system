package com.niit.hcw.service;

import com.niit.hcw.entity.AccountTransaction;
import com.niit.hcw.entity.PlatformAccount;

import java.math.BigDecimal;

/**
 * 账户服务接口
 * 负责平台账户入账和交易流水记录
 * Requirements: 4.1, 4.2, 4.3
 */
public interface AccountService {

    /**
     * 平台账户入账（用户支付）
     * 
     * @param amount 入账金额
     * @param orderNo 关联订单号
     * @param lotId 停车场ID
     * @param operatorId 运营商ID
     * @param remark 备注
     * @return 交易流水记录
     * Requirements: 4.1, 4.2
     */
    AccountTransaction creditPlatformAccount(BigDecimal amount, String orderNo, Long lotId, Long operatorId, String remark);

    /**
     * 记录交易流水
     * 
     * @param accountType 账户类型：platform 或 operator
     * @param accountId 账户ID
     * @param transType 交易类型：user_payment, settlement_out, settlement_in, refund
     * @param amount 交易金额
     * @param balanceAfter 交易后余额
     * @param orderNo 关联订单号（可选）
     * @param settlementId 关联分账记录ID（可选）
     * @param remark 备注
     * @return 交易流水记录
     * Requirements: 4.2, 4.3
     */
    AccountTransaction recordTransaction(String accountType, Long accountId, String transType,
                                         BigDecimal amount, BigDecimal balanceAfter,
                                         String orderNo, Long settlementId, String remark);

    /**
     * 获取平台账户（如果不存在则初始化）
     * 
     * @return 平台账户
     * Requirements: 4.1
     */
    PlatformAccount getOrInitPlatformAccount();

    /**
     * 获取平台账户当前余额
     * 
     * @return 平台账户余额
     * Requirements: 4.1
     */
    BigDecimal getPlatformBalance();
}
