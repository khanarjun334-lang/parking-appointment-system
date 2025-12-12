package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "PricingRuleItemController-定价规则项接口", description = "收费规则明细管理")
@RequestMapping("/pricing-rule-items")
public class PricingRuleItemController extends BaseController<PricingRuleItemService, PricingRuleItem> {}
