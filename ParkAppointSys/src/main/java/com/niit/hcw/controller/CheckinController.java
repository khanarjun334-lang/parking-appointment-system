package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import com.niit.hcw.common.Result;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@Tag(name = "CheckinController-入场记录接口", description = "车辆入场与签到记录管理")
@RequestMapping("/checkins")
public class CheckinController extends BaseController<CheckinService, Checkin> {
    @PostMapping("/entry")
    @Operation(summary = "车辆入场", description = "生成入场记录，并激活预约与占用车位")
    public Result<Checkin> entry(@RequestParam Long lotId,
                                 @RequestParam String vehiclePlate,
                                 @RequestParam(required = false) Long reservationId,
                                 @RequestParam(required = false) Long gateId,
                                 @RequestParam(required = false) LocalDateTime entryTime,
                                 @RequestParam(required = false) String entryImage) {
        Checkin c = service.entry(lotId, vehiclePlate, reservationId, gateId, entryTime, entryImage);
        return Result.success(c);
    }

    @PostMapping("/{checkinId}/exit")
    @Operation(summary = "车辆出场", description = "完善出场记录，完成预约并释放车位")
    public Result<Checkin> exit(@PathVariable Long checkinId,
                                @RequestParam(required = false) Long gateId,
                                @RequestParam(required = false) LocalDateTime exitTime,
                                @RequestParam(required = false) String exitImage,
                                @RequestParam(required = false) BigDecimal parkingFee) {
        Checkin c = service.exit(checkinId, gateId, exitTime, exitImage, parkingFee);
        return Result.success(c);
    }
}
