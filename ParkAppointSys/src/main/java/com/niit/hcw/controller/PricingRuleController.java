package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "PricingRuleController-定价规则接口", description = "停车收费规则管理")
@RequestMapping("/pricing-rules")
public class PricingRuleController extends BaseController<PricingRuleService, PricingRule> {}
