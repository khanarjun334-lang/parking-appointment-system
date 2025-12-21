package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.common.Result;
import com.niit.hcw.dto.ReservationCreateRequest;
import com.niit.hcw.entity.Reservation;
import com.niit.hcw.service.ReservationService;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import com.niit.hcw.service.ParkingLotService;
import com.niit.hcw.service.UserService;
import com.niit.hcw.entity.ParkingLot;
import com.niit.hcw.entity.User;
import com.niit.hcw.entity.OperatorParkingLot;
import com.niit.hcw.service.OperatorParkingLotService;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Set;
import java.util.HashSet;

@RestController
@Tag(name = "ReservationController-预约接口", description = "停车预约管理")
@RequestMapping("/reservations")
public class ReservationController extends BaseController<ReservationService, Reservation> {
    @Autowired
    private ParkingLotService parkingLotService;
    @Autowired
    private UserService userService;
    @Autowired
    private OperatorParkingLotService operatorParkingLotService;
    @Override
    @GetMapping("/page")
    @Operation(summary = "分页查询", description = "支持按订单号、车牌号、状态搜索")
    public Result<IPage<Reservation>> page(
            @RequestParam(defaultValue = "1") @Parameter(description = "当前页码") Integer current,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") Integer size) {
        String orderNo = null;
        String vehiclePlate = null;
        String status = null;
        String lotIdStr = null;
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            orderNo = request.getParameter("orderNo");
            vehiclePlate = request.getParameter("vehiclePlate");
            status = request.getParameter("status");
            lotIdStr = request.getParameter("lotId");
        }
        LambdaQueryWrapper<Reservation> qw = new LambdaQueryWrapper<>();
        if (orderNo != null && !orderNo.trim().isEmpty()) {
            qw.like(Reservation::getOrderNo, orderNo.trim());
        }
        if (vehiclePlate != null && !vehiclePlate.trim().isEmpty()) {
            qw.like(Reservation::getVehiclePlate, vehiclePlate.trim());
        }
        if (status != null && !status.trim().isEmpty()) {
            qw.eq(Reservation::getStatus, status.trim());
        }
        if (lotIdStr != null && !lotIdStr.trim().isEmpty()) {
            try {
                Long lotId = Long.parseLong(lotIdStr.trim());
                qw.eq(Reservation::getLotId, lotId);
            } catch (NumberFormatException ignored) {}
        }
        if (StpUtil.hasRole("operator")) {
            Long userId = StpUtil.getLoginIdAsLong();
            User u = userService.getById(userId);
            if (u != null && u.getOperatorId() != null) {
                List<Long> mappedIds = operatorParkingLotService.list(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<OperatorParkingLot>()
                        .eq(OperatorParkingLot::getOperatorId, u.getOperatorId()))
                        .stream().map(OperatorParkingLot::getLotId).collect(Collectors.toList());
                List<ParkingLot> ownedLots = parkingLotService.list(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ParkingLot>().eq(ParkingLot::getOperatorId, u.getOperatorId()));
                Set<Long> unionIds = new HashSet<>(mappedIds);
                unionIds.addAll(ownedLots.stream().map(ParkingLot::getId).collect(Collectors.toSet()));
                if (!unionIds.isEmpty()) {
                    qw.in(Reservation::getLotId, unionIds);
                } else {
                    qw.eq(Reservation::getLotId, -1L);
                }
            } else {
                qw.eq(Reservation::getLotId, -1L);
            }
        }
        IPage<Reservation> page = service.page(new Page<>(current, size), qw);
        return Result.success(page);
    }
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

    @GetMapping("/order/{orderNo}")
    @Operation(summary = "订单详情(按订单号)", description = "返回当前登录用户可访问的订单信息")
    public Result<Reservation> getByOrderNo(@PathVariable String orderNo) {
        StpUtil.checkLogin();
        Reservation r = service.getOne(new LambdaQueryWrapper<Reservation>().eq(Reservation::getOrderNo, orderNo));
        if (r == null) {
            return Result.success(null);
        }

        if (StpUtil.hasRole("admin")) {
            return Result.success(r);
        }

        Long userId = StpUtil.getLoginIdAsLong();
        if (StpUtil.hasRole("operator")) {
            User u = userService.getById(userId);
            if (u == null || u.getOperatorId() == null) {
                throw new com.niit.hcw.exception.BusinessException(com.niit.hcw.common.ResultCode.FORBIDDEN);
            }
            List<Long> mappedIds = operatorParkingLotService.list(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<OperatorParkingLot>()
                    .eq(OperatorParkingLot::getOperatorId, u.getOperatorId()))
                    .stream().map(OperatorParkingLot::getLotId).collect(Collectors.toList());
            List<ParkingLot> ownedLots = parkingLotService.list(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ParkingLot>()
                    .eq(ParkingLot::getOperatorId, u.getOperatorId()));
            Set<Long> unionIds = new HashSet<>(mappedIds);
            unionIds.addAll(ownedLots.stream().map(ParkingLot::getId).collect(Collectors.toSet()));
            if (!unionIds.contains(r.getLotId())) {
                throw new com.niit.hcw.exception.BusinessException(com.niit.hcw.common.ResultCode.FORBIDDEN);
            }
            return Result.success(r);
        }

        if (r.getUserId() == null || !r.getUserId().equals(userId)) {
            throw new com.niit.hcw.exception.BusinessException(com.niit.hcw.common.ResultCode.FORBIDDEN);
        }
        return Result.success(r);
    }
}
