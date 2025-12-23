package com.niit.hcw.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.niit.hcw.entity.UserTransaction;

import java.math.BigDecimal;

/**
 * 用户账户服务接口
 * 负责用户余额管理、充值、扣款、退款和交易记录
 * Requirements: 3.2, 4.2, 4.3, 4.4, 5.1, 5.2, 5.3, 7.1, 7.2, 7.3, 7.4
 */
public interface UserAccountService {

    /**
     * 获取用户余额
     * 
     * @param userId 用户ID
     * @return 用户余额
     * Requirements: 5.4
     */
    BigDecimal getBalance(Long userId);

    /**
     * 发起充值
     * 
     * @param userId 用户ID
     * @param amount 充值金额
     * @param channel 支付渠道：wechat, alipay
     * @return 交易记录（包含transactionId用于后续回调）
     * Requirements: 5.1
     */
    UserTransaction initiateRecharge(Long userId, BigDecimal amount, String channel);

    /**
     * 处理充值回调
     * 
     * @param transactionId 外部交易号
     * @param success 是否成功
     * Requirements: 5.2, 5.3
     */
    void handleRechargeCallback(String transactionId, boolean success);

    /**
     * 扣款（超时补缴）
     * 
     * @param userId 用户ID
     * @param amount 扣款金额（正数）
     * @param orderNo 关联订单号
     * @param remark 备注
     * @return 是否扣款成功
     * Requirements: 4.2, 4.3, 4.4
     */
    boolean deduct(Long userId, BigDecimal amount, String orderNo, String remark);

    /**
     * 退款（提前离场）
     * 
     * @param userId 用户ID
     * @param amount 退款金额（正数）
     * @param orderNo 关联订单号
     * @param remark 备注
     * @return 是否退款成功
     * Requirements: 3.2, 3.3
     */
    boolean refund(Long userId, BigDecimal amount, String orderNo, String remark);

    /**
     * 检查余额是否充足
     * 
     * @param userId 用户ID
     * @param amount 需要的金额
     * @return 余额是否充足
     * Requirements: 4.2
     */
    boolean isBalanceSufficient(Long userId, BigDecimal amount);

    /**
     * 获取交易记录（分页）
     * 
     * @param userId 用户ID
     * @param current 当前页
     * @param size 每页大小
     * @param type 交易类型（可选）：recharge, payment, refund, surcharge
     * @return 交易记录分页
     * Requirements: 7.4
     */
    IPage<UserTransaction> getTransactions(Long userId, Integer current, Integer size, String type);
}
