package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "CheckinController-入场记录接口", description = "车辆入场与签到记录管理")
@RequestMapping("/checkins")
public class CheckinController extends BaseController<CheckinService, Checkin> {}
