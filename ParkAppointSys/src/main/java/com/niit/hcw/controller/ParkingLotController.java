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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import com.niit.hcw.common.Result;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hcw.dto.ParkingLotNearbyResponse;
import cn.dev33.satoken.stp.StpUtil;
import com.niit.hcw.service.UserService;
import com.niit.hcw.entity.User;
import com.niit.hcw.service.OperatorParkingLotService;
import com.niit.hcw.entity.OperatorParkingLot;
import com.niit.hcw.mapper.ParkingSpaceMapper;
import com.niit.hcw.entity.ParkingSpace;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.HashSet;
import java.util.Set;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import javax.servlet.http.HttpServletRequest;

@RestController
@Tag(name = "ParkingLotController-停车场接口", description = "停车场基础信息管理")
@RequestMapping("/parking-lots")
public class ParkingLotController extends BaseController<ParkingLotService, ParkingLot> {
    @Autowired
    private UserService userService;
    @Autowired
    private OperatorParkingLotService operatorParkingLotService;
    @Autowired
    private ParkingSpaceMapper parkingSpaceMapper;

    /**
     * 计算可用车位数（通过车位表）
     * 仅在需要自动计算时使用
     */
    private Integer calculateAvailableSpacesFromParkingSpace(Long lotId) {
        Long c = parkingSpaceMapper.selectCount(new LambdaQueryWrapper<ParkingSpace>()
                .eq(ParkingSpace::getLotId, lotId)
                .eq(ParkingSpace::getStatus, "available"));
        return c == null ? 0 : c.intValue();
    }
    
    /**
     * 获取可用车位数
     * 优先使用数据库中手动设置的值，如果为null则通过车位表计算
     */
    private Integer getAvailableSpaces(ParkingLot lot) {
        // 如果数据库中已有值（包括0），直接返回
        if (lot.getAvailableSpaces() != null) {
            return lot.getAvailableSpaces();
        }
        // 否则通过车位表计算
        return calculateAvailableSpacesFromParkingSpace(lot.getId());
    }
    @Override
    @PostMapping
    @Operation(summary = "新增停车场", description = "运营角色创建时自动绑定所属运营商，默认停用待审核")
    public com.niit.hcw.common.Result<Boolean> save(@RequestBody ParkingLot entity) {
        if (cn.dev33.satoken.stp.StpUtil.hasRole("operator")) {
            Long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
            User u = userService.getById(userId);
            if (u == null || u.getOperatorId() == null) {
                throw new com.niit.hcw.exception.BusinessException("当前运营用户未绑定任何运营商，无法创建停车场");
            }
            entity.setOperatorId(u.getOperatorId());
            entity.setEnabled(0);
        }
        boolean ok = service.save(entity);
        if (ok && cn.dev33.satoken.stp.StpUtil.hasRole("operator")) {
            Long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
            User u = userService.getById(userId);
            if (u != null && u.getOperatorId() != null && entity.getId() != null) {
                OperatorParkingLot rel = new OperatorParkingLot();
                rel.setOperatorId(u.getOperatorId());
                rel.setLotId(entity.getId());
                try {
                    operatorParkingLotService.save(rel);
                } catch (Exception ignored) {}
            }
        }
        return com.niit.hcw.common.Result.success(ok);
    }
    @Override
    @PutMapping
    @Operation(summary = "更新停车场", description = "运营角色仅可更新自己运营商的停车场，且不可自行启用")
    public com.niit.hcw.common.Result<Boolean> update(@RequestBody ParkingLot entity) {
        if (cn.dev33.satoken.stp.StpUtil.hasRole("operator")) {
            Long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
            User u = userService.getById(userId);
            if (u == null || u.getOperatorId() == null) {
                throw new com.niit.hcw.exception.BusinessException("当前运营用户未绑定任何运营商，无法更新停车场");
            }
            ParkingLot existing = service.getById(entity.getId());
            if (existing == null || existing.getOperatorId() == null || !existing.getOperatorId().equals(u.getOperatorId())) {
                throw new com.niit.hcw.exception.BusinessException(com.niit.hcw.common.ResultCode.FORBIDDEN, "禁止更新其它运营商停车场");
            }
            entity.setOperatorId(existing.getOperatorId());
            if (entity.getEnabled() != null) {
                entity.setEnabled(existing.getEnabled());
            }
        }
        return com.niit.hcw.common.Result.success(service.updateById(entity));
    }
    @Override
    @GetMapping("/list")
    @Operation(summary = "列表查询(按角色过滤)", description = "运营角色仅可查看所属运营商的停车场列表")
    public com.niit.hcw.common.Result<List<ParkingLot>> list() {
        if (cn.dev33.satoken.stp.StpUtil.hasRole("operator")) {
            Long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
            User u = userService.getById(userId);
            if (u != null && u.getOperatorId() != null) {
                List<Long> mappedIds = operatorParkingLotService.list(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<OperatorParkingLot>()
                        .eq(OperatorParkingLot::getOperatorId, u.getOperatorId()))
                        .stream().map(OperatorParkingLot::getLotId).collect(Collectors.toList());
                Set<Long> unionIds = new HashSet<>(mappedIds);
                List<ParkingLot> ownedLots = service.list(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ParkingLot>()
                        .eq(ParkingLot::getOperatorId, u.getOperatorId()));
                unionIds.addAll(ownedLots.stream().map(ParkingLot::getId).collect(Collectors.toSet()));
                List<ParkingLot> lots = unionIds.isEmpty()
                        ? java.util.Collections.emptyList()
                        : service.list(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ParkingLot>().in(ParkingLot::getId, unionIds));
                if (lots != null) {
                    for (ParkingLot lot : lots) {
                        if (lot != null && lot.getId() != null) {
                            lot.setAvailableSpaces(getAvailableSpaces(lot));
                        }
                    }
                }
                return com.niit.hcw.common.Result.success(lots);
            } else {
                return com.niit.hcw.common.Result.success(java.util.Collections.emptyList());
            }
        }
        List<ParkingLot> lots = service.list();
        if (lots != null) {
            for (ParkingLot lot : lots) {
                if (lot != null && lot.getId() != null) {
                    lot.setAvailableSpaces(getAvailableSpaces(lot));
                }
            }
        }
        return com.niit.hcw.common.Result.success(lots);
    }
    @Override
    @GetMapping("/{id}")
    @Operation(summary = "查询实体(按角色过滤)", description = "运营角色仅可查看所属运营商的停车场")
    public com.niit.hcw.common.Result<ParkingLot> get(@PathVariable @io.swagger.v3.oas.annotations.Parameter(description = "主键ID") Long id) {
        ParkingLot lot = service.getById(id);
        if (lot == null) {
            return com.niit.hcw.common.Result.success(null);
        }
        if (cn.dev33.satoken.stp.StpUtil.hasRole("operator")) {
            Long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
            User u = userService.getById(userId);
            boolean allowed = false;
            if (u != null && u.getOperatorId() != null) {
                if (u.getOperatorId().equals(lot.getOperatorId())) {
                    allowed = true;
                } else {
                    List<Long> mappedIds = operatorParkingLotService.list(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<OperatorParkingLot>()
                            .eq(OperatorParkingLot::getOperatorId, u.getOperatorId()))
                            .stream().map(OperatorParkingLot::getLotId).collect(Collectors.toList());
                    allowed = mappedIds.contains(id);
                }
            }
            if (!allowed) {
                throw new com.niit.hcw.exception.BusinessException(com.niit.hcw.common.ResultCode.FORBIDDEN, "禁止访问其它运营商停车场");
            }
        }
        lot.setAvailableSpaces(getAvailableSpaces(lot));
        return com.niit.hcw.common.Result.success(lot);
    }
    @Override
    @GetMapping("/page")
    @Operation(summary = "分页查询", description = "支持按名称、地址、状态模糊/精确搜索")
    public Result<IPage<ParkingLot>> page(
            @RequestParam(defaultValue = "1") @Parameter(description = "当前页码") Integer current,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") Integer size) {
        String name = null;
        String address = null;
        String enabledStr = null;
        String operatorIdStr = null;
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            name = request.getParameter("name");
            address = request.getParameter("address");
            enabledStr = request.getParameter("enabled");
            operatorIdStr = request.getParameter("operatorId");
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
        if (StpUtil.hasRole("operator")) {
            Long userId = StpUtil.getLoginIdAsLong();
            User u = userService.getById(userId);
            if (u != null && u.getOperatorId() != null) {
                List<Long> mappedIds = operatorParkingLotService.list(new LambdaQueryWrapper<OperatorParkingLot>()
                        .eq(OperatorParkingLot::getOperatorId, u.getOperatorId()))
                        .stream().map(OperatorParkingLot::getLotId).collect(Collectors.toList());
                List<ParkingLot> ownedLots = service.list(new LambdaQueryWrapper<ParkingLot>()
                        .eq(ParkingLot::getOperatorId, u.getOperatorId()));
                Set<Long> unionIds = new HashSet<>(mappedIds);
                unionIds.addAll(ownedLots.stream().map(ParkingLot::getId).collect(Collectors.toSet()));
                if (unionIds.isEmpty()) {
                    qw.eq(ParkingLot::getId, -1L);
                } else {
                    qw.in(ParkingLot::getId, unionIds);
                }
            } else {
                qw.eq(ParkingLot::getOperatorId, -1L);
            }
        } else {
            if (operatorIdStr != null && !operatorIdStr.trim().isEmpty()) {
                try {
                    Long operatorId = Long.parseLong(operatorIdStr.trim());
                    List<Long> mappedIds = operatorParkingLotService.list(new LambdaQueryWrapper<OperatorParkingLot>()
                            .eq(OperatorParkingLot::getOperatorId, operatorId))
                            .stream().map(OperatorParkingLot::getLotId).collect(Collectors.toList());
                    qw.eq(ParkingLot::getOperatorId, operatorId).or().in(!mappedIds.isEmpty(), ParkingLot::getId, mappedIds);
                } catch (NumberFormatException ignored) {}
            }
        }
        IPage<ParkingLot> page = service.page(new Page<>(current, size), qw);
        if (page != null && page.getRecords() != null) {
            for (ParkingLot lot : page.getRecords()) {
                if (lot != null && lot.getId() != null) {
                    lot.setAvailableSpaces(getAvailableSpaces(lot));
                }
            }
        }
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
                dto.setAvailableSpaces(getAvailableSpaces(lot));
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

    @GetMapping("/{id}/share-code")
    @Operation(summary = "获取分享码", description = "返回用于邀请其它运营商共同管理的分享码")
    public Result<String> shareCode(@PathVariable Long id) {
        ParkingLot lot = service.getById(id);
        if (lot == null) {
            throw new com.niit.hcw.exception.BusinessException(com.niit.hcw.common.ResultCode.FAILED, "停车场不存在");
        }
        String code = "LOT-" + Long.toString(id, 36).toUpperCase();
        return Result.success(code);
    }

    @PostMapping("/join")
    @Operation(summary = "通过分享码加入管理", description = "运营角色使用分享码加入管理该停车场")
    public Result<Boolean> joinByShareCode(@RequestParam("code") String code) {
        cn.dev33.satoken.stp.StpUtil.checkLogin();
        if (!cn.dev33.satoken.stp.StpUtil.hasRole("operator")) {
            throw new com.niit.hcw.exception.BusinessException(com.niit.hcw.common.ResultCode.FORBIDDEN);
        }
        Long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        User u = userService.getById(userId);
        if (u == null || u.getOperatorId() == null) {
            throw new com.niit.hcw.exception.BusinessException("未绑定运营商，禁止加入");
        }
        if (code == null || !code.startsWith("LOT-")) {
            throw new com.niit.hcw.exception.BusinessException("分享码无效");
        }
        String part = code.substring(4).toLowerCase();
        Long lotId;
        try {
            lotId = Long.parseLong(part, 36);
        } catch (Exception e) {
            throw new com.niit.hcw.exception.BusinessException("分享码无效");
        }
        ParkingLot lot = service.getById(lotId);
        if (lot == null) {
            throw new com.niit.hcw.exception.BusinessException("停车场不存在");
        }
        List<OperatorParkingLot> existing = operatorParkingLotService.list(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<OperatorParkingLot>()
                .eq(OperatorParkingLot::getOperatorId, u.getOperatorId())
                .eq(OperatorParkingLot::getLotId, lotId));
        if (existing.isEmpty()) {
            OperatorParkingLot rel = new OperatorParkingLot();
            rel.setOperatorId(u.getOperatorId());
            rel.setLotId(lotId);
            operatorParkingLotService.save(rel);
        }
        return Result.success(true);
    }
}
