package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "ParkingSpaceController-车位接口", description = "停车位信息与状态管理")
@RequestMapping("/parking-spaces")
public class ParkingSpaceController extends BaseController<ParkingSpaceService, ParkingSpace> {}
