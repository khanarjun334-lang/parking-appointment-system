package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "ReservationSlotController-预约时段接口", description = "预约时段与可用性管理")
@RequestMapping("/reservation-slots")
public class ReservationSlotController extends BaseController<ReservationSlotService, ReservationSlot> {}
