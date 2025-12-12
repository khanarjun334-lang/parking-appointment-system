package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.Reservation;
import com.niit.hcw.service.ReservationService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "ReservationController-预约接口", description = "停车预约管理")
@RequestMapping("/reservations")
public class ReservationController extends BaseController<ReservationService, Reservation> {
}
