package com.niit.hcw.controller.admin;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hcw.common.Result;
import com.niit.hcw.entity.*;
import com.niit.hcw.mapper.*;
import com.niit.hcw.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 账户管理控制器（管理员）
 * 提供用户充值记录、平台账户、运营商账户查询接口
 */
@RestController
@Tag(name = "AccountManageController-账户管理", description = "管理员账户管理接口")
@RequestMapping("/admin/accounts")
@SaCheckRole("admin")
public class AccountManageController {

    private final UserTransactionMapper userTransactionMapper;
    private final PlatformAccountMapper platformAccountMapper;
    private final OperatorAccountMapper operatorAccountMapper;
    private final AccountTransactionMapper accountTransactionMapper;
    private final OperatorMapper operatorMapper;
    private final AccountService accountService;

    public AccountManageController(UserTransactionMapper userTransactionMapper,
                                   PlatformAccountMapper platformAccountMapper,
                                   OperatorAccountMapper operatorAccountMapper,
                                   AccountTransactionMapper accountTransactionMapper,
                                   OperatorMapper operatorMapper,
                                   AccountService accountService) {
        this.userTransactionMapper = userTransactionMapper;
        this.platformAccountMapper = platformAccountMapper;
        this.operatorAccountMapper = operatorAccountMapper;
        this.accountTransactionMapper = accountTransactionMapper;
        this.operatorMapper = operatorMapper;
        this.accountService = accountService;
    }

    /**
     * 获取账户概览（平台账户余额、运营商账户总余额、用户充值总额）
     */
    @GetMapping("/overview")
    @Operation(summary = "获取账户概览", description = "获取平台账户、运营商账户、用户充值的汇总数据")
    public Result<Map<String, Object>> getAccountOverview() {
        Map<String, Object> overview = new HashMap<>();
        
        // 平台账户余额
        PlatformAccount platformAccount = accountService.getOrInitPlatformAccount();
        overview.put("platformBalance", platformAccount.getBalance());
        overview.put("platformFrozenAmount", platformAccount.getFrozenAmount());
        
        // 运营商账户总余额
        List<OperatorAccount> operatorAccounts = operatorAccountMapper.selectList(null);
        BigDecimal totalOperatorBalance = operatorAccounts.stream()
                .map(OperatorAccount::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        overview.put("totalOperatorBalance", totalOperatorBalance);
        overview.put("operatorCount", operatorAccounts.size());
        
        // 用户充值总额
        LambdaQueryWrapper<UserTransaction> rechargeQuery = new LambdaQueryWrapper<>();
        rechargeQuery.eq(UserTransaction::getTransType, "recharge")
                .eq(UserTransaction::getRemark, "充值成功");
        List<UserTransaction> rechargeRecords = userTransactionMapper.selectList(rechargeQuery);
        BigDecimal totalRecharge = rechargeRecords.stream()
                .map(UserTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        overview.put("totalUserRecharge", totalRecharge);
        overview.put("rechargeCount", rechargeRecords.size());
        
        return Result.success(overview);
    }

    /**
     * 获取用户充值记录列表
     */
    @GetMapping("/user-transactions")
    @Operation(summary = "获取用户交易记录", description = "获取所有用户的交易记录列表")
    public Result<IPage<UserTransaction>> getUserTransactions(
            @RequestParam(defaultValue = "1") @Parameter(description = "当前页码") Integer current,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") Integer size,
            @RequestParam(required = false) @Parameter(description = "交易类型") String type,
            @RequestParam(required = false) @Parameter(description = "用户ID") Long userId) {
        
        Page<UserTransaction> page = new Page<>(current, size);
        LambdaQueryWrapper<UserTransaction> queryWrapper = new LambdaQueryWrapper<>();
        
        if (type != null && !type.trim().isEmpty()) {
            queryWrapper.eq(UserTransaction::getTransType, type);
        }
        if (userId != null) {
            queryWrapper.eq(UserTransaction::getUserId, userId);
        }
        queryWrapper.orderByDesc(UserTransaction::getCreatedAt);
        
        IPage<UserTransaction> result = userTransactionMapper.selectPage(page, queryWrapper);
        return Result.success(result);
    }

    /**
     * 获取平台账户信息
     */
    @GetMapping("/platform")
    @Operation(summary = "获取平台账户", description = "获取平台账户余额和冻结金额")
    public Result<PlatformAccount> getPlatformAccount() {
        PlatformAccount account = accountService.getOrInitPlatformAccount();
        return Result.success(account);
    }

    /**
     * 获取平台账户交易流水
     */
    @GetMapping("/platform/transactions")
    @Operation(summary = "获取平台账户流水", description = "获取平台账户的交易流水记录")
    public Result<IPage<AccountTransaction>> getPlatformTransactions(
            @RequestParam(defaultValue = "1") @Parameter(description = "当前页码") Integer current,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") Integer size,
            @RequestParam(required = false) @Parameter(description = "交易类型") String transType) {
        
        Page<AccountTransaction> page = new Page<>(current, size);
        LambdaQueryWrapper<AccountTransaction> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AccountTransaction::getAccountType, "platform");
        
        if (transType != null && !transType.trim().isEmpty()) {
            queryWrapper.eq(AccountTransaction::getTransType, transType);
        }
        queryWrapper.orderByDesc(AccountTransaction::getCreatedAt);
        
        IPage<AccountTransaction> result = accountTransactionMapper.selectPage(page, queryWrapper);
        return Result.success(result);
    }

    /**
     * 获取运营商账户列表
     */
    @GetMapping("/operators")
    @Operation(summary = "获取运营商账户列表", description = "获取所有运营商的账户信息")
    public Result<IPage<Map<String, Object>>> getOperatorAccounts(
            @RequestParam(defaultValue = "1") @Parameter(description = "当前页码") Integer current,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") Integer size) {
        
        Page<OperatorAccount> page = new Page<>(current, size);
        IPage<OperatorAccount> accountPage = operatorAccountMapper.selectPage(page, null);
        
        // 关联运营商名称
        Page<Map<String, Object>> resultPage = new Page<>(current, size);
        resultPage.setTotal(accountPage.getTotal());
        resultPage.setRecords(accountPage.getRecords().stream().map(account -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", account.getId());
            map.put("operatorId", account.getOperatorId());
            map.put("balance", account.getBalance());
            map.put("frozenAmount", account.getFrozenAmount());
            map.put("settlementRatio", account.getSettlementRatio());
            map.put("updatedAt", account.getUpdatedAt());
            
            // 获取运营商名称
            Operator operator = operatorMapper.selectById(account.getOperatorId());
            map.put("operatorName", operator != null ? operator.getName() : "未知");
            return map;
        }).collect(Collectors.toList()));
        
        return Result.success(resultPage);
    }

    /**
     * 获取运营商账户交易流水
     */
    @GetMapping("/operators/{operatorId}/transactions")
    @Operation(summary = "获取运营商账户流水", description = "获取指定运营商的账户交易流水")
    public Result<IPage<AccountTransaction>> getOperatorTransactions(
            @PathVariable @Parameter(description = "运营商ID") Long operatorId,
            @RequestParam(defaultValue = "1") @Parameter(description = "当前页码") Integer current,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") Integer size) {
        
        // 先获取运营商账户ID
        LambdaQueryWrapper<OperatorAccount> accountQuery = new LambdaQueryWrapper<>();
        accountQuery.eq(OperatorAccount::getOperatorId, operatorId);
        OperatorAccount account = operatorAccountMapper.selectOne(accountQuery);
        
        if (account == null) {
            return Result.success(new Page<>());
        }
        
        Page<AccountTransaction> page = new Page<>(current, size);
        LambdaQueryWrapper<AccountTransaction> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AccountTransaction::getAccountType, "operator")
                .eq(AccountTransaction::getAccountId, account.getId())
                .orderByDesc(AccountTransaction::getCreatedAt);
        
        IPage<AccountTransaction> result = accountTransactionMapper.selectPage(page, queryWrapper);
        return Result.success(result);
    }
}
