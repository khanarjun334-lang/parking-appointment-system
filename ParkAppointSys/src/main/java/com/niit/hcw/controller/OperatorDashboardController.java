package com.niit.hcw.controller;

import com.niit.hcw.common.Result;
import com.niit.hcw.entity.ParkingLot;
import com.niit.hcw.entity.Reservation;
import com.niit.hcw.entity.User;
import com.niit.hcw.service.ParkingLotService;
import com.niit.hcw.service.ReservationService;
import com.niit.hcw.service.UserService;
import com.niit.hcw.service.OperatorParkingLotService;
import com.niit.hcw.entity.OperatorParkingLot;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.beans.factory.annotation.Autowired;
import cn.dev33.satoken.stp.StpUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.stream.Collectors;

@RestController
@Tag(name = "OperatorDashboardController-运营看板接口", description = "运营商营收与停车场状态汇总")
@RequestMapping("/operator-dashboard")
public class OperatorDashboardController {
    @Autowired
    private ParkingLotService parkingLotService;
    @Autowired
    private ReservationService reservationService;
    @Autowired
    private UserService userService;
    @Autowired
    private OperatorParkingLotService operatorParkingLotService;

    @GetMapping("/summary")
    @Operation(summary = "汇总数据", description = "返回今日营收、本月营收、停车场数量与可用车位等")
    public Result<Map<String, Object>> summary(@RequestParam(required = false) @Parameter(description = "运营商ID(管理员可指定)") Long operatorIdParam) {
        Long operatorId = null;
        if (StpUtil.hasRole("operator")) {
            Long userId = StpUtil.getLoginIdAsLong();
            User u = userService.getById(userId);
            if (u != null) {
                operatorId = u.getOperatorId();
            }
        } else if (operatorIdParam != null) {
            operatorId = operatorIdParam;
        }

        List<ParkingLot> lots;
        if (operatorId != null) {
            List<Long> mappedIds = operatorParkingLotService.list(new LambdaQueryWrapper<OperatorParkingLot>()
                    .eq(OperatorParkingLot::getOperatorId, operatorId))
                    .stream().map(OperatorParkingLot::getLotId).collect(java.util.stream.Collectors.toList());
            java.util.Set<Long> unionIds = new java.util.HashSet<>(mappedIds);
            List<ParkingLot> owned = parkingLotService.list(new LambdaQueryWrapper<ParkingLot>().eq(ParkingLot::getOperatorId, operatorId));
            unionIds.addAll(owned.stream().map(ParkingLot::getId).collect(java.util.stream.Collectors.toSet()));
            lots = unionIds.isEmpty() ? java.util.Collections.emptyList()
                    : parkingLotService.list(new LambdaQueryWrapper<ParkingLot>().in(ParkingLot::getId, unionIds));
        } else {
            lots = parkingLotService.list();
        }
        List<Long> lotIds = lots.stream().map(ParkingLot::getId).collect(Collectors.toList());

        LocalDateTime startToday = LocalDate.now().atStartOfDay();
        LocalDateTime endToday = startToday.plusDays(1);
        LocalDateTime startMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime endMonth = startMonth.plusMonths(1);

        List<Reservation> todayRes = lotIds.isEmpty() ? new ArrayList<>() :
                reservationService.list(new LambdaQueryWrapper<Reservation>()
                        .in(Reservation::getLotId, lotIds)
                        .isNotNull(Reservation::getPayTime)
                        .ge(Reservation::getPayTime, startToday)
                        .lt(Reservation::getPayTime, endToday)
                        .in(Reservation::getStatus, java.util.Arrays.asList("PAID", "completed")));
        BigDecimal todayRevenue = todayRes.stream()
                .map(r -> r.getPayAmount() == null ? BigDecimal.ZERO : r.getPayAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Reservation> monthRes = lotIds.isEmpty() ? new ArrayList<>() :
                reservationService.list(new LambdaQueryWrapper<Reservation>()
                        .in(Reservation::getLotId, lotIds)
                        .isNotNull(Reservation::getPayTime)
                        .ge(Reservation::getPayTime, startMonth)
                        .lt(Reservation::getPayTime, endMonth)
                        .in(Reservation::getStatus, java.util.Arrays.asList("PAID", "completed")));
        BigDecimal monthRevenue = monthRes.stream()
                .map(r -> r.getPayAmount() == null ? BigDecimal.ZERO : r.getPayAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int totalLots = lots.size();
        int enabledLots = (int) lots.stream().filter(l -> l.getEnabled() != null && l.getEnabled() == 1).count();
        int totalSpaces = lots.stream().mapToInt(l -> l.getTotalSpaces() == null ? 0 : l.getTotalSpaces()).sum();
        int availableSpaces = lots.stream().mapToInt(l -> l.getAvailableSpaces() == null ? 0 : l.getAvailableSpaces()).sum();

        Map<Long, BigDecimal> lotRevenue = new HashMap<>();
        for (Reservation r : monthRes) {
            BigDecimal amt = r.getPayAmount() == null ? BigDecimal.ZERO : r.getPayAmount();
            lotRevenue.put(r.getLotId(), lotRevenue.getOrDefault(r.getLotId(), BigDecimal.ZERO).add(amt));
        }
        List<Map<String, Object>> topLots = new ArrayList<>();
        for (ParkingLot lot : lots) {
            Map<String, Object> item = new HashMap<>();
            item.put("lotId", lot.getId());
            item.put("name", lot.getName());
            item.put("revenue", lotRevenue.getOrDefault(lot.getId(), BigDecimal.ZERO));
            topLots.add(item);
        }
        topLots.sort((a, b) -> ((BigDecimal) b.get("revenue")).compareTo((BigDecimal) a.get("revenue")));
        if (topLots.size() > 10) {
            topLots = topLots.subList(0, 10);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("operatorId", operatorId);
        data.put("todayRevenue", todayRevenue);
        data.put("monthRevenue", monthRevenue);
        data.put("totalLots", totalLots);
        data.put("enabledLots", enabledLots);
        data.put("totalSpaces", totalSpaces);
        data.put("availableSpaces", availableSpaces);
        data.put("topLots", topLots);
        return Result.success(data);
    }
}
