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
@Tag(name = "PricingRuleController-定价规则接口", description = "停车收费规则管理")
@RequestMapping("/pricing-rules")
public class PricingRuleController extends BaseController<PricingRuleService, PricingRule> {
    @Autowired
    private UserService userService;
    @Autowired
    private OperatorParkingLotService operatorParkingLotService;
    @Autowired
    private ParkingLotService parkingLotService;

    @Override
    @GetMapping("/page")
    @Operation(summary = "分页查询", description = "支持按停车场、名称、类型搜索")
    public Result<IPage<PricingRule>> page(
            @RequestParam(defaultValue = "1") @Parameter(description = "当前页码") Integer current,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") Integer size) {
        String lotIdStr = null;
        String name = null;
        String ruleType = null;
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            lotIdStr = request.getParameter("lotId");
            name = request.getParameter("name");
            ruleType = request.getParameter("ruleType");
        }
        LambdaQueryWrapper<PricingRule> qw = new LambdaQueryWrapper<>();
        if (lotIdStr != null && !lotIdStr.trim().isEmpty()) {
            try {
                Long lotId = Long.parseLong(lotIdStr.trim());
                qw.eq(PricingRule::getLotId, lotId);
            } catch (NumberFormatException ignored) {}
        }
        if (name != null && !name.trim().isEmpty()) {
            qw.like(PricingRule::getName, name.trim());
        }
        if (ruleType != null && !ruleType.trim().isEmpty()) {
            qw.eq(PricingRule::getRuleType, ruleType.trim());
        }
        if (StpUtil.hasRole("operator")) {
            Long userId = StpUtil.getLoginIdAsLong();
            User u = userService.getById(userId);
            if (u != null && u.getOperatorId() != null) {
                List<Long> mappedIds = operatorParkingLotService.list(new LambdaQueryWrapper<OperatorParkingLot>()
                        .eq(OperatorParkingLot::getOperatorId, u.getOperatorId()))
                        .stream().map(OperatorParkingLot::getLotId).collect(Collectors.toList());
                List<ParkingLot> ownedLots = parkingLotService.list(new LambdaQueryWrapper<ParkingLot>()
                        .eq(ParkingLot::getOperatorId, u.getOperatorId()));
                Set<Long> unionIds = new java.util.HashSet<>(mappedIds);
                unionIds.addAll(ownedLots.stream().map(ParkingLot::getId).collect(Collectors.toSet()));
                if (unionIds.isEmpty()) {
                    qw.eq(PricingRule::getLotId, -1L);
                } else {
                    qw.in(PricingRule::getLotId, unionIds);
                }
            } else {
                qw.eq(PricingRule::getLotId, -1L);
            }
        }
        IPage<PricingRule> page = service.page(new Page<>(current, size), qw);
        return Result.success(page);
    }

    @Override
    @PostMapping
    @Operation(summary = "新增计费规则", description = "运营角色仅可为自身管理的停车场创建规则")
    public Result<Boolean> save(@org.springframework.web.bind.annotation.RequestBody PricingRule entity) {
        if (StpUtil.hasRole("operator")) {
            Long userId = StpUtil.getLoginIdAsLong();
            User u = userService.getById(userId);
            if (u == null || u.getOperatorId() == null) {
                throw new BusinessException(ResultCode.FORBIDDEN, "未绑定运营商，禁止操作");
            }
            Long lotId = entity.getLotId();
            if (lotId == null) {
                throw new BusinessException(ResultCode.FAILED, "缺少停车场ID");
            }
            List<Long> mappedIds = operatorParkingLotService.list(new LambdaQueryWrapper<OperatorParkingLot>()
                    .eq(OperatorParkingLot::getOperatorId, u.getOperatorId()))
                    .stream().map(OperatorParkingLot::getLotId).collect(Collectors.toList());
            List<ParkingLot> ownedLots = parkingLotService.list(new LambdaQueryWrapper<ParkingLot>()
                    .eq(ParkingLot::getOperatorId, u.getOperatorId()));
            java.util.Set<Long> unionIds = new java.util.HashSet<>(mappedIds);
            unionIds.addAll(ownedLots.stream().map(ParkingLot::getId).collect(Collectors.toSet()));
            if (!unionIds.contains(lotId)) {
                throw new BusinessException(ResultCode.FORBIDDEN, "禁止为其它运营商停车场创建规则");
            }
        }
        return Result.success(service.save(entity));
    }

    @Override
    @PutMapping
    @Operation(summary = "更新计费规则", description = "运营角色仅可更新自身管理的停车场的规则")
    public Result<Boolean> update(@org.springframework.web.bind.annotation.RequestBody PricingRule entity) {
        if (StpUtil.hasRole("operator")) {
            PricingRule existing = service.getById(entity.getId());
            if (existing == null) {
                throw new BusinessException(ResultCode.FAILED, "规则不存在");
            }
            Long userId = StpUtil.getLoginIdAsLong();
            User u = userService.getById(userId);
            if (u == null || u.getOperatorId() == null) {
                throw new BusinessException(ResultCode.FORBIDDEN, "未绑定运营商，禁止操作");
            }
            List<Long> mappedIds = operatorParkingLotService.list(new LambdaQueryWrapper<OperatorParkingLot>()
                    .eq(OperatorParkingLot::getOperatorId, u.getOperatorId()))
                    .stream().map(OperatorParkingLot::getLotId).collect(Collectors.toList());
            List<ParkingLot> ownedLots = parkingLotService.list(new LambdaQueryWrapper<ParkingLot>()
                    .eq(ParkingLot::getOperatorId, u.getOperatorId()));
            java.util.Set<Long> unionIds = new java.util.HashSet<>(mappedIds);
            unionIds.addAll(ownedLots.stream().map(ParkingLot::getId).collect(Collectors.toSet()));
            Long lotId = existing.getLotId();
            if (!unionIds.contains(lotId)) {
                throw new BusinessException(ResultCode.FORBIDDEN, "禁止更新其它运营商停车场的规则");
            }
            entity.setLotId(lotId);
        }
        return Result.success(service.updateById(entity));
    }
}
