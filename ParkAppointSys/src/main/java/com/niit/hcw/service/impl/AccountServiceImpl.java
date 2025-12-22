package com.niit.hcw.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.niit.hcw.entity.AccountTransaction;
import com.niit.hcw.entity.PlatformAccount;
import com.niit.hcw.mapper.AccountTransactionMapper;
import com.niit.hcw.mapper.PlatformAccountMapper;
import com.niit.hcw.service.AccountService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 账户服务实现
 * 负责平台账户入账和交易流水记录
 * Requirements: 4.1, 4.2, 4.3
 */
@Service
public class AccountServiceImpl implements AccountService {

    private final PlatformAccountMapper platformAccountMapper;
    private final AccountTransactionMapper accountTransactionMapper;

    /**
     * 平台账户固定ID（单例模式，系统只有一个平台账户）
     */
    private static final Long PLATFORM_ACCOUNT_ID = 1L;

    public AccountServiceImpl(PlatformAccountMapper platformAccountMapper,
                              AccountTransactionMapper accountTransactionMapper) {
        this.platformAccountMapper = platformAccountMapper;
        this.accountTransactionMapper = accountTransactionMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AccountTransaction creditPlatformAccount(BigDecimal amount, String orderNo,
                                                     Long lotId, Long operatorId, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("入账金额必须大于0");
        }

        // 获取或初始化平台账户
        PlatformAccount platformAccount = getOrInitPlatformAccount();

        // 更新平台账户余额（原子操作）
        BigDecimal newBalance = platformAccount.getBalance().add(amount);
        
        LambdaUpdateWrapper<PlatformAccount> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(PlatformAccount::getId, platformAccount.getId())
                .set(PlatformAccount::getBalance, newBalance)
                .set(PlatformAccount::getUpdatedAt, LocalDateTime.now());
        platformAccountMapper.update(null, updateWrapper);

        // 记录交易流水
        String transRemark = remark;
        if (transRemark == null || transRemark.trim().isEmpty()) {
            transRemark = "用户支付入账";
        }
        
        return recordTransaction(
                "platform",
                PLATFORM_ACCOUNT_ID,
                "user_payment",
                amount,
                newBalance,
                orderNo,
                null,
                transRemark
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AccountTransaction recordTransaction(String accountType, Long accountId, String transType,
                                                 BigDecimal amount, BigDecimal balanceAfter,
                                                 String orderNo, Long settlementId, String remark) {
        AccountTransaction transaction = new AccountTransaction();
        transaction.setAccountType(accountType);
        transaction.setAccountId(accountId);
        transaction.setTransType(transType);
        transaction.setAmount(amount);
        transaction.setBalanceAfter(balanceAfter);
        transaction.setOrderNo(orderNo);
        transaction.setSettlementId(settlementId);
        transaction.setRemark(remark);

        accountTransactionMapper.insert(transaction);
        return transaction;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PlatformAccount getOrInitPlatformAccount() {
        PlatformAccount account = platformAccountMapper.selectById(PLATFORM_ACCOUNT_ID);
        
        if (account == null) {
            // 初始化平台账户
            account = new PlatformAccount();
            account.setId(PLATFORM_ACCOUNT_ID);
            account.setBalance(BigDecimal.ZERO);
            account.setFrozenAmount(BigDecimal.ZERO);
            account.setUpdatedAt(LocalDateTime.now());
            platformAccountMapper.insert(account);
        }
        
        return account;
    }

    @Override
    public BigDecimal getPlatformBalance() {
        PlatformAccount account = getOrInitPlatformAccount();
        return account.getBalance();
    }
}
