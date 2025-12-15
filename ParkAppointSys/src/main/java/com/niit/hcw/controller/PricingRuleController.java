package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.common.Result;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import javax.servlet.http.HttpServletRequest;

@RestController
@Tag(name = "PricingRuleController-定价规则接口", description = "停车收费规则管理")
@RequestMapping("/pricing-rules")
public class PricingRuleController extends BaseController<PricingRuleService, PricingRule> {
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
        IPage<PricingRule> page = service.page(new Page<>(current, size), qw);
        return Result.success(page);
    }
}
