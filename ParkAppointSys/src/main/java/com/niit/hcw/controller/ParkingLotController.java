package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.ParkingLot;
import com.niit.hcw.service.ParkingLotService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.niit.hcw.common.Result;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hcw.dto.ParkingLotNearbyResponse;
import com.niit.hcw.entity.ParkingLot;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import javax.servlet.http.HttpServletRequest;

@RestController
@Tag(name = "ParkingLotController-停车场接口", description = "停车场基础信息管理")
@RequestMapping("/parking-lots")
public class ParkingLotController extends BaseController<ParkingLotService, ParkingLot> {
    @Override
    @GetMapping("/page")
    @Operation(summary = "分页查询", description = "支持按名称、地址、状态模糊/精确搜索")
    public Result<IPage<ParkingLot>> page(
            @RequestParam(defaultValue = "1") @Parameter(description = "当前页码") Integer current,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") Integer size) {
        String name = null;
        String address = null;
        String enabledStr = null;
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            name = request.getParameter("name");
            address = request.getParameter("address");
            enabledStr = request.getParameter("enabled");
        }
        LambdaQueryWrapper<ParkingLot> qw = new LambdaQueryWrapper<>();
        if (name != null && !name.trim().isEmpty()) {
            qw.like(ParkingLot::getName, name.trim());
        }
        if (address != null && !address.trim().isEmpty()) {
            qw.like(ParkingLot::getAddress, address.trim());
        }
        if (enabledStr != null && !enabledStr.trim().isEmpty()) {
            try {
                Integer enabled = Integer.parseInt(enabledStr.trim());
                qw.eq(ParkingLot::getEnabled, enabled);
            } catch (NumberFormatException ignored) {}
        }
        IPage<ParkingLot> page = service.page(new Page<>(current, size), qw);
        return Result.success(page);
    }
    @GetMapping("/nearby")
    @Operation(summary = "附近停车场", description = "按半径搜索附近停车场并返回距离")
    public Result<List<ParkingLotNearbyResponse>> nearby(
            @RequestParam @Parameter(description = "纬度") Double latitude,
            @RequestParam @Parameter(description = "经度") Double longitude,
            @RequestParam(defaultValue = "3") @Parameter(description = "半径(公里)") Double radiusKm) {
        double latRad = Math.toRadians(latitude);
        double latDelta = radiusKm / 111.0;
        double lonDelta = radiusKm / (111.0 * Math.cos(latRad));
        double minLat = latitude - latDelta;
        double maxLat = latitude + latDelta;
        double minLon = longitude - lonDelta;
        double maxLon = longitude + lonDelta;

        List<ParkingLot> lots = service.list(new LambdaQueryWrapper<ParkingLot>()
                .eq(ParkingLot::getEnabled, 1)
                .between(ParkingLot::getLatitude, minLat, maxLat)
                .between(ParkingLot::getLongitude, minLon, maxLon));

        List<ParkingLotNearbyResponse> result = new ArrayList<>();
        for (ParkingLot lot : lots) {
            double dist = haversine(latitude, longitude,
                    lot.getLatitude().doubleValue(), lot.getLongitude().doubleValue());
            if (dist <= radiusKm + 1e-6) {
                ParkingLotNearbyResponse dto = new ParkingLotNearbyResponse();
                dto.setId(lot.getId());
                dto.setName(lot.getName());
                dto.setAddress(lot.getAddress());
                dto.setLongitude(lot.getLongitude());
                dto.setLatitude(lot.getLatitude());
                dto.setAvailableSpaces(lot.getAvailableSpaces());
                dto.setTotalSpaces(lot.getTotalSpaces());
                dto.setRating(lot.getRating());
                dto.setReviewCount(lot.getReviewCount());
                dto.setDistanceKm(dist);
                result.add(dto);
            }
        }
        result.sort(Comparator.comparing(ParkingLotNearbyResponse::getDistanceKm)
                .thenComparing((a, b) -> Integer.compare(b.getAvailableSpaces() == null ? 0 : b.getAvailableSpaces(),
                        a.getAvailableSpaces() == null ? 0 : a.getAvailableSpaces())));
        return Result.success(result);
    }

    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371.0; // km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
