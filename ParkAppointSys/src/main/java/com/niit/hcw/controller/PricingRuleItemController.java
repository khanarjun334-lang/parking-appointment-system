package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.common.Result;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hcw.exception.BusinessException;
import com.niit.hcw.common.ResultCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import cn.dev33.satoken.stp.StpUtil;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@Tag(name = "PricingRuleItemController-定价规则项接口", description = "收费规则明细管理")
@RequestMapping("/pricing-rule-items")
public class PricingRuleItemController extends BaseController<PricingRuleItemService, PricingRuleItem> {
    @Autowired
    private PricingRuleService pricingRuleService;
    @Autowired
    private UserService userService;
    @Autowired
    private OperatorParkingLotService operatorParkingLotService;
    @Autowired
    private ParkingLotService parkingLotService;

    @Override
    @GetMapping("/page")
    @Operation(summary = "分页查询", description = "支持按规则ID、日期类型搜索")
    public Result<IPage<PricingRuleItem>> page(
            @RequestParam(defaultValue = "1") @Parameter(description = "当前页码") Integer current,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") Integer size) {
        String ruleIdStr = null;
        String dayType = null;
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            ruleIdStr = request.getParameter("ruleId");
            dayType = request.getParameter("dayType");
        }
        LambdaQueryWrapper<PricingRuleItem> qw = new LambdaQueryWrapper<>();
        if (ruleIdStr != null && !ruleIdStr.trim().isEmpty()) {
            try {
                Long ruleId = Long.parseLong(ruleIdStr.trim());
                qw.eq(PricingRuleItem::getRuleId, ruleId);
            } catch (NumberFormatException ignored) {}
        }
        if (dayType != null && !dayType.trim().isEmpty()) {
            qw.eq(PricingRuleItem::getDayType, dayType.trim());
        }
        if (StpUtil.hasRole("operator")) {
            Long userId = StpUtil.getLoginIdAsLong();
            User u = userService.getById(userId);
            if (u != null && u.getOperatorId() != null) {
                List<Long> mappedLotIds = operatorParkingLotService.list(new LambdaQueryWrapper<OperatorParkingLot>()
                        .eq(OperatorParkingLot::getOperatorId, u.getOperatorId()))
                        .stream().map(OperatorParkingLot::getLotId).collect(Collectors.toList());
                List<ParkingLot> ownedLots = parkingLotService.list(new LambdaQueryWrapper<ParkingLot>()
                        .eq(ParkingLot::getOperatorId, u.getOperatorId()));
                Set<Long> unionLotIds = new java.util.HashSet<>(mappedLotIds);
                unionLotIds.addAll(ownedLots.stream().map(ParkingLot::getId).collect(Collectors.toSet()));
                if (unionLotIds.isEmpty()) {
                    qw.eq(PricingRuleItem::getRuleId, -1L);
                } else {
                    List<Long> allowedRuleIds = pricingRuleService.list(new LambdaQueryWrapper<PricingRule>()
                            .in(PricingRule::getLotId, unionLotIds))
                            .stream().map(PricingRule::getId).collect(Collectors.toList());
                    if (allowedRuleIds.isEmpty()) {
                        qw.eq(PricingRuleItem::getRuleId, -1L);
                    } else {
                        qw.in(PricingRuleItem::getRuleId, allowedRuleIds);
                    }
                }
            } else {
                qw.eq(PricingRuleItem::getRuleId, -1L);
            }
        }
        IPage<PricingRuleItem> page = service.page(new Page<>(current, size), qw);
        return Result.success(page);
    }

    @Override
    @PostMapping
    @Operation(summary = "新增规则明细", description = "运营角色仅可为自身管理的停车场规则创建明细")
    public Result<Boolean> save(@org.springframework.web.bind.annotation.RequestBody PricingRuleItem entity) {
        if (StpUtil.hasRole("operator")) {
            Long ruleId = entity.getRuleId();
            if (ruleId == null) {
                throw new BusinessException(ResultCode.FAILED, "缺少规则ID");
            }
            PricingRule rule = pricingRuleService.getById(ruleId);
            if (rule == null) {
                throw new BusinessException(ResultCode.FAILED, "规则不存在");
            }
            Long userId = StpUtil.getLoginIdAsLong();
            User u = userService.getById(userId);
            if (u == null || u.getOperatorId() == null) {
                throw new BusinessException(ResultCode.FORBIDDEN, "未绑定运营商，禁止操作");
            }
            List<Long> mappedLotIds = operatorParkingLotService.list(new LambdaQueryWrapper<OperatorParkingLot>()
                    .eq(OperatorParkingLot::getOperatorId, u.getOperatorId()))
                    .stream().map(OperatorParkingLot::getLotId).collect(Collectors.toList());
            List<ParkingLot> ownedLots = parkingLotService.list(new LambdaQueryWrapper<ParkingLot>()
                    .eq(ParkingLot::getOperatorId, u.getOperatorId()));
            java.util.Set<Long> unionLotIds = new java.util.HashSet<>(mappedLotIds);
            unionLotIds.addAll(ownedLots.stream().map(ParkingLot::getId).collect(Collectors.toSet()));
            if (!unionLotIds.contains(rule.getLotId())) {
                throw new BusinessException(ResultCode.FORBIDDEN, "禁止为其它运营商规则创建明细");
            }
        }
        return Result.success(service.save(entity));
    }

    @Override
    @PutMapping
    @Operation(summary = "更新规则明细", description = "运营角色仅可更新自身管理的停车场规则明细")
    public Result<Boolean> update(@org.springframework.web.bind.annotation.RequestBody PricingRuleItem entity) {
        if (StpUtil.hasRole("operator")) {
            PricingRuleItem existing = service.getById(entity.getId());
            if (existing == null) {
                throw new BusinessException(ResultCode.FAILED, "规则明细不存在");
            }
            PricingRule rule = pricingRuleService.getById(existing.getRuleId());
            if (rule == null) {
                throw new BusinessException(ResultCode.FAILED, "规则不存在");
            }
            Long userId = StpUtil.getLoginIdAsLong();
            User u = userService.getById(userId);
            if (u == null || u.getOperatorId() == null) {
                throw new BusinessException(ResultCode.FORBIDDEN, "未绑定运营商，禁止操作");
            }
            List<Long> mappedLotIds = operatorParkingLotService.list(new LambdaQueryWrapper<OperatorParkingLot>()
                    .eq(OperatorParkingLot::getOperatorId, u.getOperatorId()))
                    .stream().map(OperatorParkingLot::getLotId).collect(Collectors.toList());
            List<ParkingLot> ownedLots = parkingLotService.list(new LambdaQueryWrapper<ParkingLot>()
                    .eq(ParkingLot::getOperatorId, u.getOperatorId()));
            java.util.Set<Long> unionLotIds = new java.util.HashSet<>(mappedLotIds);
            unionLotIds.addAll(ownedLots.stream().map(ParkingLot::getId).collect(Collectors.toSet()));
            if (!unionLotIds.contains(rule.getLotId())) {
                throw new BusinessException(ResultCode.FORBIDDEN, "禁止更新其它运营商规则的明细");
            }
            entity.setRuleId(existing.getRuleId());
        }
        return Result.success(service.updateById(entity));
    }
}
