package com.niit.hcw.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hcw.common.ResultCode;
import com.niit.hcw.entity.User;
import com.niit.hcw.entity.UserTransaction;
import com.niit.hcw.exception.BusinessException;
import com.niit.hcw.mapper.UserMapper;
import com.niit.hcw.mapper.UserTransactionMapper;
import com.niit.hcw.service.UserAccountService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * 用户账户服务实现
 * Requirements: 3.2, 4.2, 4.3, 4.4, 5.1, 5.2, 5.3, 7.1, 7.2, 7.3, 7.4
 */
@Service
public class UserAccountServiceImpl implements UserAccountService {

    private final UserMapper userMapper;
    private final UserTransactionMapper userTransactionMapper;

    public UserAccountServiceImpl(UserMapper userMapper, UserTransactionMapper userTransactionMapper) {
        this.userMapper = userMapper;
        this.userTransactionMapper = userTransactionMapper;
    }

    @Override
    public BigDecimal getBalance(Long userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "用户ID不能为空");
        }
        
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST, "用户不存在");
        }
        
        return user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserTransaction initiateRecharge(Long userId, BigDecimal amount, String channel) {
        // 参数校验
        if (userId == null) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "用户ID不能为空");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "充值金额必须大于0");
        }
        if (channel == null || channel.trim().isEmpty()) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "支付渠道不能为空");
        }
        
        // 验证支付渠道
        // Requirements: 5.1
        if (!"wechat".equals(channel) && !"alipay".equals(channel)) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "不支持的支付渠道");
        }
        
        // 获取用户
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST, "用户不存在");
        }
        
        BigDecimal balanceBefore = user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO;
        BigDecimal balanceAfter = balanceBefore.add(amount);
        
        // 生成交易号
        String transactionId = UUID.randomUUID().toString().replace("-", "");
        
        // 直接更新用户余额（模拟充值，学习项目直接到账）
        LambdaUpdateWrapper<User> userUpdateWrapper = new LambdaUpdateWrapper<>();
        userUpdateWrapper.eq(User::getId, userId)
                .set(User::getBalance, balanceAfter);
        userMapper.update(null, userUpdateWrapper);
        
        // 创建充值成功的交易记录
        // Requirements: 5.1
        UserTransaction transaction = new UserTransaction();
        transaction.setUserId(userId);
        transaction.setTransType("recharge");
        transaction.setAmount(amount);
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(balanceAfter);
        transaction.setChannel(channel);
        transaction.setTransactionId(transactionId);
        transaction.setRemark("充值成功");
        userTransactionMapper.insert(transaction);
        
        return transaction;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleRechargeCallback(String transactionId, boolean success) {
        if (transactionId == null || transactionId.trim().isEmpty()) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "交易号不能为空");
        }
        
        // 查询交易记录
        UserTransaction transaction = userTransactionMapper.selectOne(
                new LambdaQueryWrapper<UserTransaction>()
                        .eq(UserTransaction::getTransactionId, transactionId)
                        .eq(UserTransaction::getTransType, "recharge"));
        
        if (transaction == null) {
            throw new BusinessException(ResultCode.FAILED, "交易记录不存在");
        }
        
        // 检查是否已处理（幂等性）
        if (!"充值待支付".equals(transaction.getRemark())) {
            return;  // 已处理过，直接返回
        }
        
        if (success) {
            // 充值成功，更新用户余额
            // Requirements: 5.2
            User user = userMapper.selectById(transaction.getUserId());
            if (user == null) {
                throw new BusinessException(ResultCode.USER_NOT_EXIST, "用户不存在");
            }
            
            BigDecimal balanceBefore = user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO;
            BigDecimal balanceAfter = balanceBefore.add(transaction.getAmount());
            
            // 更新用户余额
            LambdaUpdateWrapper<User> userUpdateWrapper = new LambdaUpdateWrapper<>();
            userUpdateWrapper.eq(User::getId, transaction.getUserId())
                    .set(User::getBalance, balanceAfter);
            userMapper.update(null, userUpdateWrapper);
            
            // 更新交易记录
            // Requirements: 5.3
            LambdaUpdateWrapper<UserTransaction> transUpdateWrapper = new LambdaUpdateWrapper<>();
            transUpdateWrapper.eq(UserTransaction::getId, transaction.getId())
                    .set(UserTransaction::getBalanceBefore, balanceBefore)
                    .set(UserTransaction::getBalanceAfter, balanceAfter)
                    .set(UserTransaction::getRemark, "充值成功");
            userTransactionMapper.update(null, transUpdateWrapper);
        } else {
            // 充值失败，更新交易记录状态
            LambdaUpdateWrapper<UserTransaction> transUpdateWrapper = new LambdaUpdateWrapper<>();
            transUpdateWrapper.eq(UserTransaction::getId, transaction.getId())
                    .set(UserTransaction::getRemark, "充值失败");
            userTransactionMapper.update(null, transUpdateWrapper);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deduct(Long userId, BigDecimal amount, String orderNo, String remark) {
        // 参数校验
        if (userId == null) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "用户ID不能为空");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "扣款金额必须大于0");
        }
        
        // 获取用户
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST, "用户不存在");
        }
        
        BigDecimal balanceBefore = user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO;
        
        // 检查余额是否充足
        // Requirements: 4.2, 4.4
        if (balanceBefore.compareTo(amount) < 0) {
            return false;
        }
        
        BigDecimal balanceAfter = balanceBefore.subtract(amount);
        
        // 更新用户余额（使用乐观锁）
        // Requirements: 4.3
        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, userId)
                .ge(User::getBalance, amount)  // 确保余额充足
                .set(User::getBalance, balanceAfter);
        
        int updated = userMapper.update(null, updateWrapper);
        if (updated == 0) {
            return false;
        }
        
        // 创建交易记录
        // Requirements: 4.5, 7.1, 7.2, 7.3
        UserTransaction transaction = new UserTransaction();
        transaction.setUserId(userId);
        transaction.setTransType("surcharge");
        transaction.setAmount(amount.negate());  // 扣款为负数
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(balanceAfter);
        transaction.setOrderNo(orderNo);
        transaction.setRemark(remark != null ? remark : "超时补缴");
        userTransactionMapper.insert(transaction);
        
        return true;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean refund(Long userId, BigDecimal amount, String orderNo, String remark) {
        // 参数校验
        if (userId == null) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "用户ID不能为空");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "退款金额必须大于0");
        }
        
        // 获取用户
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST, "用户不存在");
        }
        
        BigDecimal balanceBefore = user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO;
        BigDecimal balanceAfter = balanceBefore.add(amount);
        
        // 更新用户余额
        // Requirements: 3.2
        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, userId)
                .set(User::getBalance, balanceAfter);
        
        int updated = userMapper.update(null, updateWrapper);
        if (updated == 0) {
            throw new BusinessException(ResultCode.FAILED, "退款失败，用户状态已变更");
        }
        
        // 创建交易记录
        // Requirements: 3.3, 7.1, 7.2, 7.3
        UserTransaction transaction = new UserTransaction();
        transaction.setUserId(userId);
        transaction.setTransType("refund");
        transaction.setAmount(amount);  // 退款为正数
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(balanceAfter);
        transaction.setOrderNo(orderNo);
        transaction.setRemark(remark != null ? remark : "提前离场退款");
        userTransactionMapper.insert(transaction);
        
        return true;
    }

    @Override
    public boolean isBalanceSufficient(Long userId, BigDecimal amount) {
        if (userId == null || amount == null) {
            return false;
        }
        
        BigDecimal balance = getBalance(userId);
        return balance.compareTo(amount) >= 0;
    }

    @Override
    public IPage<UserTransaction> getTransactions(Long userId, Integer current, Integer size, String type) {
        if (userId == null) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "用户ID不能为空");
        }
        
        // 默认分页参数
        int pageNum = current != null && current > 0 ? current : 1;
        int pageSize = size != null && size > 0 ? size : 10;
        
        Page<UserTransaction> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<UserTransaction> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserTransaction::getUserId, userId);
        
        // 按类型筛选
        // Requirements: 7.4
        if (type != null && !type.trim().isEmpty()) {
            queryWrapper.eq(UserTransaction::getTransType, type);
        }
        
        // 按创建时间倒序
        queryWrapper.orderByDesc(UserTransaction::getCreatedAt);
        
        return userTransactionMapper.selectPage(page, queryWrapper);
    }
}
