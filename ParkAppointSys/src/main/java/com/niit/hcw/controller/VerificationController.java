package com.niit.hcw.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.niit.hcw.common.Result;
import com.niit.hcw.common.ResultCode;
import com.niit.hcw.dto.ExitFeePreviewVO;
import com.niit.hcw.dto.VerificationResultVO;
import com.niit.hcw.exception.BusinessException;
import com.niit.hcw.service.VerificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

/**
 * 核销控制器
 * 提供入场核销、出场核销和费用预览接口
 * Requirements: 1.4, 2.4
 */
@RestController
@Tag(name = "VerificationController-核销接口", description = "停车场入场/出场核销管理")
@RequestMapping("/verification")
public class VerificationController {

    private final VerificationService verificationService;

    public VerificationController(VerificationService verificationService) {
        this.verificationService = verificationService;
    }

    /**
     * 入场核销
     * Requirements: 1.1, 1.2, 1.3, 1.4
     */
    @PostMapping("/entry")
    @Operation(summary = "入场核销", description = "运营端扫码订单二维码，确认用户入场")
    public Result<VerificationResultVO> verifyEntry(
            @RequestParam @Parameter(description = "订单号") String orderNo) {
        // 权限校验 - 只有 admin 或 operator 角色可以执行核销
        // Requirements: 1.4
        checkVerificationPermission();
        
        Long operatorUserId = StpUtil.getLoginIdAsLong();
        VerificationResultVO result = verificationService.verifyEntry(orderNo, operatorUserId);
        
        if ("success".equals(result.getStatus())) {
            return Result.success(result);
        } else {
            return Result.failed(result.getMessage());
        }
    }

    /**
     * 出场核销
     * Requirements: 2.1, 2.2, 2.3, 2.4
     */
    @PostMapping("/exit")
    @Operation(summary = "出场核销", description = "运营端扫码订单二维码，确认用户出场并结算费用")
    public Result<VerificationResultVO> verifyExit(
            @RequestParam @Parameter(description = "订单号") String orderNo) {
        // 权限校验 - 只有 admin 或 operator 角色可以执行核销
        // Requirements: 2.4
        checkVerificationPermission();
        
        Long operatorUserId = StpUtil.getLoginIdAsLong();
        VerificationResultVO result = verificationService.verifyExit(orderNo, operatorUserId);
        
        if ("success".equals(result.getStatus())) {
            return Result.success(result);
        } else {
            return Result.failed(result.getMessage());
        }
    }

    /**
     * 预览出场费用
     * 不实际执行核销，仅计算费用供运营端展示
     * Requirements: 2.2, 3.1, 4.1
     */
    @GetMapping("/exit/preview")
    @Operation(summary = "预览出场费用", description = "预览出场时的费用计算结果，不实际核销")
    public Result<ExitFeePreviewVO> previewExitFee(
            @RequestParam @Parameter(description = "订单号") String orderNo) {
        // 权限校验 - 只有 admin 或 operator 角色可以查看
        checkVerificationPermission();
        
        ExitFeePreviewVO preview = verificationService.previewExitFee(orderNo);
        return Result.success(preview);
    }

    /**
     * 检查核销权限
     * Requirements: 1.4, 2.4
     */
    private void checkVerificationPermission() {
        StpUtil.checkLogin();
        if (!StpUtil.hasRole("admin") && !StpUtil.hasRole("operator")) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权限执行核销操作，需要admin或operator角色");
        }
    }
}
