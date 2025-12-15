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
@Tag(name = "PricingRuleItemController-定价规则项接口", description = "收费规则明细管理")
@RequestMapping("/pricing-rule-items")
public class PricingRuleItemController extends BaseController<PricingRuleItemService, PricingRuleItem> {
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
        IPage<PricingRuleItem> page = service.page(new Page<>(current, size), qw);
        return Result.success(page);
    }
}
