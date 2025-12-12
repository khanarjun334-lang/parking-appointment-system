package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "UserVehicleController-用户车辆接口", description = "用户登记车辆信息管理")
@RequestMapping("/user-vehicles")
public class UserVehicleController extends BaseController<UserVehicleService, UserVehicle> {}
