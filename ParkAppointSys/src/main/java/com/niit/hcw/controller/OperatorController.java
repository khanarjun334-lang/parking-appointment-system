package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "OperatorController-运营人员接口", description = "运营人员信息管理")
@RequestMapping("/operators")
public class OperatorController extends BaseController<OperatorService, Operator> {}
