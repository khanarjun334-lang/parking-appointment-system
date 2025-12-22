package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.common.Result;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 运营商管理控制器
 * Requirements: 5.5
 */
@RestController
@Tag(name = "OperatorController-运营人员接口", description = "运营人员信息管理")
@RequestMapping("/operators")
public class OperatorController extends BaseController<OperatorService, Operator> {

    /**
     * 新增运营商（自动创建账户）
     * 覆盖父类方法，在创建运营商时自动初始化运营商账户
     * Requirements: 5.5
     */
    @Override
    @PostMapping
    @Operation(summary = "新增运营商", description = "创建运营商并自动初始化账户")
    public Result<Boolean> save(@RequestBody Operator entity) {
        service.createOperatorWithAccount(entity);
        return Result.success(true);
    }

    /**
     * 为所有现有运营商初始化账户
     * 用于补充历史数据
     * Requirements: 5.5
     */
    @PostMapping("/init-accounts")
    @Operation(summary = "初始化所有运营商账户", description = "为所有现有运营商补充账户记录")
    public Result<Integer> initAllAccounts() {
        int count = service.initAllOperatorAccounts();
        return Result.success(count);
    }

    /**
     * 为指定运营商初始化账户
     * Requirements: 5.5
     */
    @PostMapping("/init-account/{operatorId}")
    @Operation(summary = "初始化指定运营商账户", description = "为指定运营商创建账户（如果不存在）")
    public Result<OperatorAccount> initAccount(@org.springframework.web.bind.annotation.PathVariable Long operatorId) {
        OperatorAccount account = service.initOperatorAccount(operatorId);
        return Result.success(account);
    }
}
