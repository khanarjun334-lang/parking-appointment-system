package com.niit.hcw.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hcw.entity.*;
import com.niit.hcw.mapper.*;
import com.niit.hcw.service.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 运营商服务实现
 * Requirements: 5.5
 */
@Service
public class OperatorServiceImpl extends ServiceImpl<OperatorMapper, Operator> implements OperatorService {

    private final OperatorAccountMapper operatorAccountMapper;

    /**
     * 默认分账比例：运营商获得90%
     */
    private static final BigDecimal DEFAULT_SETTLEMENT_RATIO = new BigDecimal("0.90");

    public OperatorServiceImpl(OperatorAccountMapper operatorAccountMapper) {
        this.operatorAccountMapper = operatorAccountMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Operator createOperatorWithAccount(Operator operator) {
        // 保存运营商
        this.save(operator);
        
        // 自动创建运营商账户
        initOperatorAccount(operator.getId());
        
        return operator;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OperatorAccount initOperatorAccount(Long operatorId) {
        if (operatorId == null) {
            throw new IllegalArgumentException("运营商ID不能为空");
        }

        // 检查运营商是否存在
        Operator operator = this.getById(operatorId);
        if (operator == null) {
            throw new IllegalArgumentException("运营商不存在: " + operatorId);
        }

        // 检查账户是否已存在
        LambdaQueryWrapper<OperatorAccount> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OperatorAccount::getOperatorId, operatorId);
        OperatorAccount existingAccount = operatorAccountMapper.selectOne(queryWrapper);
        
        if (existingAccount != null) {
            return existingAccount;
        }

        // 创建新账户
        OperatorAccount account = new OperatorAccount();
        account.setOperatorId(operatorId);
        account.setBalance(BigDecimal.ZERO);
        account.setFrozenAmount(BigDecimal.ZERO);
        account.setSettlementRatio(DEFAULT_SETTLEMENT_RATIO);
        account.setUpdatedAt(LocalDateTime.now());
        
        operatorAccountMapper.insert(account);
        
        return account;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int initAllOperatorAccounts() {
        // 获取所有运营商
        List<Operator> operators = this.list();
        
        int createdCount = 0;
        for (Operator operator : operators) {
            // 检查账户是否已存在
            LambdaQueryWrapper<OperatorAccount> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(OperatorAccount::getOperatorId, operator.getId());
            OperatorAccount existingAccount = operatorAccountMapper.selectOne(queryWrapper);
            
            if (existingAccount == null) {
                // 创建新账户
                OperatorAccount account = new OperatorAccount();
                account.setOperatorId(operator.getId());
                account.setBalance(BigDecimal.ZERO);
                account.setFrozenAmount(BigDecimal.ZERO);
                account.setSettlementRatio(DEFAULT_SETTLEMENT_RATIO);
                account.setUpdatedAt(LocalDateTime.now());
                
                operatorAccountMapper.insert(account);
                createdCount++;
            }
        }
        
        return createdCount;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OperatorAccount getOrInitOperatorAccount(Long operatorId) {
        if (operatorId == null) {
            throw new IllegalArgumentException("运营商ID不能为空");
        }

        // 查询现有账户
        LambdaQueryWrapper<OperatorAccount> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OperatorAccount::getOperatorId, operatorId);
        OperatorAccount account = operatorAccountMapper.selectOne(queryWrapper);
        
        if (account != null) {
            return account;
        }

        // 账户不存在，初始化
        return initOperatorAccount(operatorId);
    }
}
