package com.niit.hcw.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.niit.hcw.common.Result;
import com.niit.hcw.dto.RechargeRequest;
import com.niit.hcw.entity.UserTransaction;
import com.niit.hcw.service.UserAccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * 账户控制器
 * 提供用户账户余额查询、充值和交易记录接口
 * Requirements: 5.1, 5.4, 7.4
 */
@RestController
@Tag(name = "AccountController-账户接口", description = "用户账户余额管理")
@RequestMapping("/account")
public class AccountController {

    private final UserAccountService userAccountService;

    public AccountController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    /**
     * 获取当前用户账户余额
     * Requirements: 5.4
     */
    @GetMapping("/balance")
    @Operation(summary = "获取账户余额", description = "获取当前登录用户的账户余额")
    public Result<BigDecimal> getBalance() {
        StpUtil.checkLogin();
        Long userId = StpUtil.getLoginIdAsLong();
        BigDecimal balance = userAccountService.getBalance(userId);
        return Result.success(balance);
    }

    /**
     * 发起充值
     * Requirements: 5.1
     */
    @PostMapping("/recharge")
    @Operation(summary = "发起充值", description = "发起账户充值，返回支付信息")
    public Result<UserTransaction> recharge(@RequestBody @Validated RechargeRequest request) {
        StpUtil.checkLogin();
        Long userId = StpUtil.getLoginIdAsLong();
        
        UserTransaction transaction = userAccountService.initiateRecharge(
                userId, 
                request.getAmount(), 
                request.getChannel());
        
        return Result.success(transaction);
    }

    /**
     * 充值回调
     * 由支付平台调用，处理充值结果
     * Requirements: 5.2, 5.3
     */
    @PostMapping("/recharge/callback")
    @Operation(summary = "充值回调", description = "支付平台回调接口，处理充值结果")
    public String rechargeCallback(
            @RequestParam @Parameter(description = "交易号") String transactionId,
            @RequestParam @Parameter(description = "是否成功") boolean success) {
        try {
            userAccountService.handleRechargeCallback(transactionId, success);
            return "SUCCESS";
        } catch (Exception e) {
            return "FAIL";
        }
    }

    /**
     * 获取交易记录
     * Requirements: 7.4
     */
    @GetMapping("/transactions")
    @Operation(summary = "获取交易记录", description = "获取当前用户的交易记录列表")
    public Result<IPage<UserTransaction>> getTransactions(
            @RequestParam(defaultValue = "1") @Parameter(description = "当前页码") Integer current,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") Integer size,
            @RequestParam(required = false) @Parameter(description = "交易类型: recharge, payment, refund, surcharge") String type) {
        StpUtil.checkLogin();
        Long userId = StpUtil.getLoginIdAsLong();
        
        IPage<UserTransaction> transactions = userAccountService.getTransactions(userId, current, size, type);
        return Result.success(transactions);
    }
}
