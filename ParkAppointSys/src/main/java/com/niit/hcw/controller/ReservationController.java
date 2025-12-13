package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.Reservation;
import com.niit.hcw.service.ReservationService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import com.niit.hcw.common.Result;
import com.niit.hcw.dto.ReservationCreateRequest;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@Tag(name = "ReservationController-预约接口", description = "停车预约管理")
@RequestMapping("/reservations")
public class ReservationController extends BaseController<ReservationService, Reservation> {
    @PostMapping("/place-order")
    @Operation(summary = "预约下单", description = "选择停车场/时段，自动分配车位并生成订单")
    public Result<Reservation> placeOrder(@RequestBody @Validated ReservationCreateRequest req) {
        Long userId = StpUtil.getLoginIdAsLong();
        Reservation reservation = service.placeOrder(userId, req);
        return Result.success(reservation);
    }

    @PostMapping("/{orderNo}/cancel")
    @Operation(summary = "取消预约", description = "开始时间前可取消预约，释放占用车位")
    public Result<Boolean> cancel(@PathVariable String orderNo, @RequestParam(required = false) String reason) {
        Long userId = StpUtil.getLoginIdAsLong();
        Boolean ok = service.cancel(userId, orderNo, reason);
        return Result.success(ok);
    }

    @GetMapping("/my")
    @Operation(summary = "我的预约列表", description = "查询当前登录用户的预约订单")
    public Result<java.util.List<Reservation>> my() {
        Long userId = StpUtil.getLoginIdAsLong();
        java.util.List<Reservation> list = service.list(new LambdaQueryWrapper<Reservation>().eq(Reservation::getUserId, userId));
        return Result.success(list);
    }
}
