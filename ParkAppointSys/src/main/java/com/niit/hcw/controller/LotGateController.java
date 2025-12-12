package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "LotGateController-闸口接口", description = "停车场闸口与通道管理")
@RequestMapping("/lot-gates")
public class LotGateController extends BaseController<LotGateService, LotGate> {}
