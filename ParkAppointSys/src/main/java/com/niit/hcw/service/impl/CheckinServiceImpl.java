package com.niit.hcw.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hcw.entity.*;
import com.niit.hcw.mapper.*;
import com.niit.hcw.service.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hcw.common.ResultCode;
import com.niit.hcw.exception.BusinessException;
import java.time.LocalDateTime;
import java.time.Duration;
import java.math.BigDecimal;
import com.niit.hcw.mapper.ParkingLotMapper;
import com.niit.hcw.entity.ParkingLot;
import com.niit.hcw.entity.PricingRule;
import com.niit.hcw.entity.PricingRuleItem;
import java.util.List;

@Service
public class CheckinServiceImpl extends ServiceImpl<CheckinMapper, Checkin> implements CheckinService {
    private final ReservationMapper reservationMapper;
    private final ParkingSpaceMapper parkingSpaceMapper;
    private final ParkingLotMapper parkingLotMapper;
    private final PricingRuleMapper pricingRuleMapper;
    private final PricingRuleItemMapper pricingRuleItemMapper;

    public CheckinServiceImpl(ReservationMapper reservationMapper,
                              ParkingSpaceMapper parkingSpaceMapper,
                              ParkingLotMapper parkingLotMapper,
                              PricingRuleMapper pricingRuleMapper,
                              PricingRuleItemMapper pricingRuleItemMapper) {
        this.reservationMapper = reservationMapper;
        this.parkingSpaceMapper = parkingSpaceMapper;
        this.parkingLotMapper = parkingLotMapper;
        this.pricingRuleMapper = pricingRuleMapper;
        this.pricingRuleItemMapper = pricingRuleItemMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Checkin entry(Long lotId, String vehiclePlate, Long reservationId, Long gateId, LocalDateTime entryTime, String entryImage) {
        Reservation reservation = null;
        if (reservationId != null) {
            Long existing = this.count(new LambdaQueryWrapper<Checkin>()
                    .eq(Checkin::getReservationId, reservationId)
                    .eq(Checkin::getStatus, "parking"));
            if (existing != null && existing > 0) {
                throw new BusinessException(ResultCode.FAILED, "该订单已入场");
            }
            reservation = reservationMapper.selectById(reservationId);
            if (reservation == null) {
                throw new BusinessException(ResultCode.FAILED, "预约单不存在");
            }
            if (!"PAID".equals(reservation.getStatus())) {
                throw new BusinessException(ResultCode.FAILED, "未支付不可入场");
            }
            if (!lotId.equals(reservation.getLotId())) {
                throw new BusinessException(ResultCode.FAILED, "预约与停车场不匹配");
            }
            reservation.setStatus("active");
            reservationMapper.updateById(reservation);
            if (reservation.getSpaceId() != null) {
                ParkingSpace update = new ParkingSpace();
                update.setId(reservation.getSpaceId());
                update.setStatus("occupied");
                parkingSpaceMapper.updateById(update);
                updateLotAvailableSpaces(reservation.getLotId());
            }
        }

        Checkin c = new Checkin();
        c.setReservationId(reservationId);
        c.setLotId(lotId);
        c.setVehiclePlate(vehiclePlate);
        c.setEntryGateId(gateId);
        c.setEntryTime(entryTime != null ? entryTime : LocalDateTime.now());
        c.setEntryImage(entryImage);
        c.setStatus("parking");
        this.save(c);
        return c;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Checkin exit(Long checkinId, Long gateId, LocalDateTime exitTime, String exitImage, BigDecimal parkingFee) {
        Checkin c = this.getById(checkinId);
        if (c == null) {
            throw new BusinessException(ResultCode.FAILED, "入场记录不存在");
        }
        LocalDateTime actualExitTime = exitTime != null ? exitTime : LocalDateTime.now();
        c.setExitGateId(gateId);
        c.setExitTime(actualExitTime);
        c.setExitImage(exitImage);
        if (parkingFee == null) {
            LocalDateTime entryTimeVal = c.getEntryTime() == null ? actualExitTime : c.getEntryTime();
            if (entryTimeVal.isAfter(actualExitTime)) {
                entryTimeVal = actualExitTime;
            }
            parkingFee = calculateAmount(c.getLotId(), entryTimeVal, actualExitTime);
        }
        c.setParkingFee(parkingFee);
        c.setStatus("left");
        this.updateById(c);

        if (c.getReservationId() != null) {
            Reservation reservation = reservationMapper.selectById(c.getReservationId());
            if (reservation != null) {
                reservation.setStatus("completed");
                reservationMapper.updateById(reservation);
                if (reservation.getSpaceId() != null) {
                    ParkingSpace update = new ParkingSpace();
                    update.setId(reservation.getSpaceId());
                    update.setStatus("available");
                    parkingSpaceMapper.updateById(update);
                    updateLotAvailableSpaces(reservation.getLotId());
                }
            }
        }
        return c;
    }

    private void updateLotAvailableSpaces(Long lotId) {
        Long c = parkingSpaceMapper.selectCount(new LambdaQueryWrapper<ParkingSpace>()
                .eq(ParkingSpace::getLotId, lotId)
                .eq(ParkingSpace::getStatus, "available"));
        ParkingLot update = new ParkingLot();
        update.setId(lotId);
        update.setAvailableSpaces(c == null ? 0 : c.intValue());
        parkingLotMapper.updateById(update);
    }

    private BigDecimal calculateAmount(Long lotId, LocalDateTime start, LocalDateTime end) {
        if (lotId == null || start == null || end == null) {
            return BigDecimal.ZERO;
        }
        PricingRule rule = pricingRuleMapper.selectOne(new LambdaQueryWrapper<PricingRule>()
                .eq(PricingRule::getLotId, lotId)
                .eq(PricingRule::getIsDefault, 1)
                .orderByDesc(PricingRule::getPriority)
                .last("limit 1"));
        if (rule == null) {
            return BigDecimal.ZERO;
        }
        long minutes = Duration.between(start, end).toMinutes();
        if (minutes <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal amount = rule.getBasePrice() == null ? BigDecimal.ZERO : rule.getBasePrice();
        int baseMinutes = rule.getBaseMinutes() == null ? 0 : rule.getBaseMinutes();
        int extra = (int) Math.max(0, minutes - baseMinutes);
        List<PricingRuleItem> items = pricingRuleItemMapper.selectList(new LambdaQueryWrapper<PricingRuleItem>()
                .eq(PricingRuleItem::getRuleId, rule.getId()));
        if (extra > 0) {
            LocalDateTime cursor = start.plusMinutes(baseMinutes);
            int unit = rule.getUnitMinutes() == null ? 60 : Math.max(1, rule.getUnitMinutes());
            BigDecimal unitPriceBase = rule.getUnitPrice() == null ? BigDecimal.ZERO : rule.getUnitPrice();
            while (cursor.isBefore(end)) {
                double multiplier = resolveMultiplier(cursor, items);
                BigDecimal unitPrice = unitPriceBase.multiply(BigDecimal.valueOf(multiplier));
                amount = amount.add(unitPrice);
                cursor = cursor.plusMinutes(unit);
            }
        }
        if (rule.getDailyCap() != null && amount.compareTo(rule.getDailyCap()) > 0) {
            amount = rule.getDailyCap();
        }
        return amount;
    }

    private double resolveMultiplier(LocalDateTime dt, List<PricingRuleItem> items) {
        if (dt == null || items == null || items.isEmpty()) {
            return 1.0;
        }
        boolean weekend = dt.getDayOfWeek().getValue() >= 6;
        for (PricingRuleItem it : items) {
            String dayType = it.getDayType();
            if (!"all".equals(dayType)) {
                if ("workday".equals(dayType) && weekend) continue;
                if ("weekend".equals(dayType) && !weekend) continue;
                if ("holiday".equals(dayType)) continue;
            }
            if (it.getStartHour() != null && it.getEndHour() != null) {
                if (dt.toLocalTime().compareTo(it.getStartHour()) >= 0 && dt.toLocalTime().compareTo(it.getEndHour()) <= 0) {
                    BigDecimal m = it.getPriceMultiplier();
                    return m == null ? 1.0 : m.doubleValue();
                }
            }
        }
        return 1.0;
    }
}
