package com.niit.hcw.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.niit.hcw.common.Result;
import com.niit.hcw.common.ResultCode;
import com.niit.hcw.dto.SettlementQueryRequest;
import com.niit.hcw.dto.SettlementSummaryVO;
import com.niit.hcw.entity.Settlement;
import com.niit.hcw.entity.User;
import com.niit.hcw.exception.BusinessException;
import com.niit.hcw.service.SettlementService;
import com.niit.hcw.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * 分账记录接口
 * 
 * Requirements: 6.1, 6.2, 6.3
 * - 管理员查询所有分账记录
 * - 运营商查询自己的分账记录
 * - 分账汇总查询
 */
@RestController
@Tag(name = "SettlementController-分账记录接口", description = "分账记录查询与汇总")
@RequestMapping("/settlements")
public class SettlementController {
    
    private final SettlementService settlementService;
    private final UserService userService;
    
    public SettlementController(SettlementService settlementService, UserService userService) {
        this.settlementService = settlementService;
        this.userService = userService;
    }
    
    /**
     * 分页查询分账记录
     * 
     * Requirements: 6.1, 6.2
     * - 管理员可查询所有分账记录，支持按运营商、日期范围、状态过滤
     * - 运营商只能查询自己的分账记录
     * 
     * @param operatorId 运营商ID（管理员可指定，运营商自动填充）
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param status 状态：pending/completed/failed
     * @param current 当前页码
     * @param size 每页大小
     * @return 分账记录分页结果
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询分账记录", description = "管理员可查询所有记录，运营商只能查询自己的记录")
    public Result<IPage<Settlement>> page(
            @RequestParam(required = false) @Parameter(description = "运营商ID（管理员可指定）") Long operatorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) 
                @Parameter(description = "开始日期") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) 
                @Parameter(description = "结束日期") LocalDate endDate,
            @RequestParam(required = false) @Parameter(description = "状态：pending/completed/failed") String status,
            @RequestParam(defaultValue = "1") @Parameter(description = "当前页码") Integer current,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页大小") Integer size) {
        
        SettlementQueryRequest req = new SettlementQueryRequest();
        req.setStartDate(startDate);
        req.setEndDate(endDate);
        req.setStatus(status);
        req.setCurrent(current);
        req.setSize(size);
        
        // 权限控制
        if (StpUtil.hasRole("admin")) {
            // Requirements: 6.1 - 管理员可查询所有分账记录
            req.setOperatorId(operatorId);
            return Result.success(settlementService.querySettlements(req));
        } else if (StpUtil.hasRole("operator")) {
            // Requirements: 6.2 - 运营商只能查询自己的分账记录
            Long userId = StpUtil.getLoginIdAsLong();
            User user = userService.getById(userId);
            if (user == null || user.getOperatorId() == null) {
                throw new BusinessException(ResultCode.FAILED, "当前用户未关联运营商");
            }
            return Result.success(settlementService.queryOperatorSettlements(user.getOperatorId(), req));
        } else {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权限查询分账记录");
        }
    }
    
    /**
     * 获取分账汇总
     * 
     * Requirements: 6.3
     * - 统计指定时间范围内的分账总金额、平台服务费、运营商所得等
     * - 管理员可查询所有或指定运营商的汇总
     * - 运营商只能查询自己的汇总
     * 
     * @param operatorId 运营商ID（管理员可指定）
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 分账汇总
     */
    @GetMapping("/summary")
    @Operation(summary = "分账汇总", description = "统计指定时间范围内的分账汇总信息")
    public Result<SettlementSummaryVO> summary(
            @RequestParam(required = false) @Parameter(description = "运营商ID（管理员可指定）") Long operatorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) 
                @Parameter(description = "开始日期") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) 
                @Parameter(description = "结束日期") LocalDate endDate) {
        
        Long queryOperatorId = operatorId;
        
        // 权限控制
        if (StpUtil.hasRole("admin")) {
            // Requirements: 6.3 - 管理员可查询所有或指定运营商的汇总
            // queryOperatorId 保持传入的值（可能为 null，表示查询所有）
        } else if (StpUtil.hasRole("operator")) {
            // Requirements: 6.3 - 运营商只能查询自己的汇总
            Long userId = StpUtil.getLoginIdAsLong();
            User user = userService.getById(userId);
            if (user == null || user.getOperatorId() == null) {
                throw new BusinessException(ResultCode.FAILED, "当前用户未关联运营商");
            }
            queryOperatorId = user.getOperatorId();
        } else {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权限查询分账汇总");
        }
        
        SettlementSummaryVO summary = settlementService.getSettlementSummary(queryOperatorId, startDate, endDate);
        return Result.success(summary);
    }
    
    /**
     * 获取单个分账记录详情
     * 
     * @param id 分账记录ID
     * @return 分账记录详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "分账记录详情", description = "根据ID查询分账记录详情")
    public Result<Settlement> get(@PathVariable @Parameter(description = "分账记录ID") Long id) {
        // 这里需要通过 SettlementMapper 查询，但 SettlementService 没有提供该方法
        // 暂时返回空，后续可以扩展
        throw new BusinessException(ResultCode.FAILED, "功能暂未实现");
    }
}
