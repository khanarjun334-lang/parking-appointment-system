package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.ParkingLot;
import com.niit.hcw.service.ParkingLotService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "ParkingLotController-停车场接口", description = "停车场基础信息管理")
@RequestMapping("/parking-lots")
public class ParkingLotController extends BaseController<ParkingLotService, ParkingLot> {
}
