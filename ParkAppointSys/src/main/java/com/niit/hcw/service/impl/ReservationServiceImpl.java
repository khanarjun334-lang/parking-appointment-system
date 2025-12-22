package com.niit.hcw.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hcw.entity.Reservation;
import com.niit.hcw.mapper.ReservationMapper;
import com.niit.hcw.service.ReservationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.niit.hcw.dto.ReservationCreateRequest;
import com.niit.hcw.entity.ParkingSpace;
import com.niit.hcw.entity.PricingRule;
import com.niit.hcw.entity.PricingRuleItem;
import com.niit.hcw.entity.ReservationSlot;
import com.niit.hcw.common.ResultCode;
import com.niit.hcw.exception.BusinessException;
import com.niit.hcw.mapper.ParkingSpaceMapper;
import com.niit.hcw.mapper.PricingRuleMapper;
import com.niit.hcw.mapper.ReservationSlotMapper;
import com.niit.hcw.mapper.PricingRuleItemMapper;
import com.niit.hcw.mapper.ParkingLotMapper;
import com.niit.hcw.mapper.UserCouponMapper;
import com.niit.hcw.mapper.CouponMapper;
import com.niit.hcw.entity.ParkingLot;
import com.niit.hcw.entity.UserCoupon;
import com.niit.hcw.entity.Coupon;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class ReservationServiceImpl extends ServiceImpl<ReservationMapper, Reservation> implements ReservationService {

    private final ParkingSpaceMapper parkingSpaceMapper;
    private final ReservationSlotMapper reservationSlotMapper;
    private final PricingRuleMapper pricingRuleMapper;
    private final PricingRuleItemMapper pricingRuleItemMapper;
    private final ParkingLotMapper parkingLotMapper;
    private final UserCouponMapper userCouponMapper;
    private final CouponMapper couponMapper;

    public ReservationServiceImpl(ParkingSpaceMapper parkingSpaceMapper,
                                  ReservationSlotMapper reservationSlotMapper,
                                  PricingRuleMapper pricingRuleMapper,
                                  PricingRuleItemMapper pricingRuleItemMapper,
                                  ParkingLotMapper parkingLotMapper,
                                  UserCouponMapper userCouponMapper,
                                  CouponMapper couponMapper) {
        this.parkingSpaceMapper = parkingSpaceMapper;
        this.reservationSlotMapper = reservationSlotMapper;
        this.pricingRuleMapper = pricingRuleMapper;
        this.pricingRuleItemMapper = pricingRuleItemMapper;
        this.parkingLotMapper = parkingLotMapper;
        this.userCouponMapper = userCouponMapper;
        this.couponMapper = couponMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Reservation placeOrder(Long userId, ReservationCreateRequest req) {
        if (req.getStartTime().isAfter(req.getEndTime()) || req.getStartTime().isEqual(req.getEndTime())) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "预约时间不合法");
        }
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        if (req.getStartTime().isBefore(now)) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "开始时间不能早于当前时间");
        }

        Long spaceId = req.getSpaceId();
        if (spaceId == null) {
            for (int i = 0; i < 3; i++) {
                Long picked = pickAvailableSpace(req.getLotId(), req.getStartTime(), req.getEndTime());
                if (picked == null) {
                    break;
                }
                if (reserveSpace(req.getLotId(), picked)) {
                    spaceId = picked;
                    break;
                }
            }
            if (spaceId == null) {
                throw new BusinessException(ResultCode.PARKING_SPACE_FULL, "无可用车位");
            }
        } else {
            ParkingSpace space = parkingSpaceMapper.selectById(spaceId);
            if (space == null || !space.getLotId().equals(req.getLotId())) {
                throw new BusinessException(ResultCode.PARKING_LOT_NOT_EXIST, "车位不存在或不属于该停车场");
            }
            if (!"available".equals(space.getStatus())) {
                throw new BusinessException("车位不可用");
            }
            boolean conflict = hasSlotConflict(spaceId, req.getStartTime(), req.getEndTime());
            if (conflict) {
                throw new BusinessException(ResultCode.RESERVATION_CONFLICT, "该时段已被占用");
            }
            if (!reserveSpace(req.getLotId(), spaceId)) {
                throw new BusinessException(ResultCode.PARKING_SPACE_FULL, "车位已被占用");
            }
        }

        BigDecimal totalAmount = calculateAmount(req.getLotId(), req.getStartTime(), req.getEndTime());
        BigDecimal discountAmount = BigDecimal.ZERO;
        BigDecimal payAmount = totalAmount;
        if (payAmount.compareTo(BigDecimal.ZERO) < 0) {
            payAmount = BigDecimal.ZERO;
        }

        Reservation reservation = new Reservation();
        reservation.setOrderNo(buildOrderNo());
        reservation.setUserId(userId);
        reservation.setLotId(req.getLotId());
        reservation.setSpaceId(spaceId);
        reservation.setVehiclePlate(req.getVehiclePlate());
        reservation.setStartTime(req.getStartTime());
        reservation.setEndTime(req.getEndTime());
        reservation.setStatus("PENDING");
        reservation.setTotalAmount(totalAmount);
        reservation.setDiscountAmount(discountAmount);
        reservation.setPayAmount(payAmount);
        if (req.getCouponId() != null) {
            discountAmount = applyCoupon(userId, req.getCouponId(), totalAmount, reservation);
            payAmount = totalAmount.subtract(discountAmount);
            if (payAmount.compareTo(BigDecimal.ZERO) < 0) {
                payAmount = BigDecimal.ZERO;
            }
        }
        reservation.setDiscountAmount(discountAmount);
        reservation.setPayAmount(payAmount);
        this.save(reservation);

        ReservationSlot slot = new ReservationSlot();
        slot.setReservationId(reservation.getId());
        slot.setSpaceId(spaceId);
        slot.setSlotStart(req.getStartTime());
        slot.setSlotEnd(req.getEndTime());
        reservationSlotMapper.insert(slot);
        updateLotAvailableSpaces(reservation.getLotId());

        return reservation;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean cancel(Long userId, String orderNo, String reason) {
        Reservation reservation = this.getOne(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getOrderNo, orderNo)
                .eq(Reservation::getUserId, userId));
        if (reservation == null) {
            throw new BusinessException(ResultCode.FAILED, "订单不存在");
        }
        if (reservation.getStatus() != null && ("completed".equals(reservation.getStatus()) || "active".equals(reservation.getStatus()))) {
            throw new BusinessException(ResultCode.FAILED, "订单不可取消");
        }
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        if (reservation.getStartTime() != null && reservation.getStartTime().isBefore(now)) {
            throw new BusinessException(ResultCode.FAILED, "已到开始时间不可取消");
        }
        reservation.setStatus("cancelled");
        reservation.setCancelReason(reason);
        boolean ok = this.updateById(reservation);

        if (reservation.getSpaceId() != null) {
            reservationSlotMapper.delete(new LambdaQueryWrapper<ReservationSlot>()
                    .eq(ReservationSlot::getReservationId, reservation.getId()));
            ParkingSpace update = new ParkingSpace();
            update.setId(reservation.getSpaceId());
            update.setStatus("available");
            parkingSpaceMapper.updateById(update);
            updateLotAvailableSpaces(reservation.getLotId());
        }
        return ok;
    }

    private boolean hasSlotConflict(Long spaceId, LocalDateTime start, LocalDateTime end) {
        Long cnt = reservationSlotMapper.selectCount(new LambdaQueryWrapper<ReservationSlot>()
                .eq(ReservationSlot::getSpaceId, spaceId)
                .lt(ReservationSlot::getSlotStart, end)
                .gt(ReservationSlot::getSlotEnd, start));
        return cnt != null && cnt > 0;
    }

    private Long pickAvailableSpace(Long lotId, LocalDateTime start, LocalDateTime end) {
        List<ParkingSpace> spaces = parkingSpaceMapper.selectList(new LambdaQueryWrapper<ParkingSpace>()
                .eq(ParkingSpace::getLotId, lotId)
                .eq(ParkingSpace::getStatus, "available"));
        for (ParkingSpace s : spaces) {
            if (!hasSlotConflict(s.getId(), start, end)) {
                return s.getId();
            }
        }
        return null;
    }

    private boolean reserveSpace(Long lotId, Long spaceId) {
        LambdaUpdateWrapper<ParkingSpace> uw = new LambdaUpdateWrapper<>();
        uw.set(ParkingSpace::getStatus, "reserved")
                .eq(ParkingSpace::getId, spaceId)
                .eq(ParkingSpace::getLotId, lotId)
                .eq(ParkingSpace::getStatus, "available");
        return parkingSpaceMapper.update(null, uw) > 0;
    }

    private BigDecimal calculateAmount(Long lotId, LocalDateTime start, LocalDateTime end) {
        PricingRule rule = pricingRuleMapper.selectOne(new LambdaQueryWrapper<PricingRule>()
                .eq(PricingRule::getLotId, lotId)
                .eq(PricingRule::getIsDefault, 1)
                .orderByDesc(PricingRule::getPriority)
                .last("limit 1"));
        if (rule == null) {
            return BigDecimal.ZERO;
        }
        long minutes = Duration.between(start, end).toMinutes();
        BigDecimal amount = rule.getBasePrice();
        int extra = (int) Math.max(0, minutes - rule.getBaseMinutes());
        List<PricingRuleItem> items = pricingRuleItemMapper.selectList(new LambdaQueryWrapper<PricingRuleItem>()
                .eq(PricingRuleItem::getRuleId, rule.getId()));
        if (extra > 0) {
            LocalDateTime cursor = start.plusMinutes(rule.getBaseMinutes());
            int unit = Math.max(1, rule.getUnitMinutes());
            while (cursor.isBefore(end)) {
                double multiplier = resolveMultiplier(cursor, items);
                BigDecimal unitPrice = rule.getUnitPrice().multiply(BigDecimal.valueOf(multiplier));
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
        boolean weekend = dt.getDayOfWeek().getValue() >= 6;
        for (PricingRuleItem it : items) {
            String dayType = it.getDayType();
            if (!"all".equals(dayType)) {
                if ("workday".equals(dayType) && weekend) continue;
                if ("weekend".equals(dayType) && !weekend) continue;
                if ("holiday".equals(dayType)) continue;
            }
            if (dt.toLocalTime().compareTo(it.getStartHour()) >= 0 && dt.toLocalTime().compareTo(it.getEndHour()) <= 0) {
                BigDecimal m = it.getPriceMultiplier();
                return m == null ? 1.0 : m.doubleValue();
            }
        }
        return 1.0;
    }

    private BigDecimal applyCoupon(Long userId, Long userCouponId, BigDecimal totalAmount, Reservation reservation) {
        UserCoupon uc = userCouponMapper.selectOne(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getId, userCouponId)
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getStatus, "unused"));
        if (uc == null) {
            throw new BusinessException(ResultCode.FAILED, "优惠券不可用");
        }
        Coupon coupon = couponMapper.selectById(uc.getCouponId());
        if (coupon == null) {
            throw new BusinessException(ResultCode.FAILED, "优惠券不存在");
        }
        LocalDateTime now = LocalDateTime.now();
        if (coupon.getStartTime() != null && now.isBefore(coupon.getStartTime())) {
            throw new BusinessException(ResultCode.FAILED, "优惠券未开始");
        }
        if (coupon.getEndTime() != null && now.isAfter(coupon.getEndTime())) {
            throw new BusinessException(ResultCode.FAILED, "优惠券已过期");
        }
        if (coupon.getMinSpend() != null && totalAmount.compareTo(coupon.getMinSpend()) < 0) {
            throw new BusinessException(ResultCode.FAILED, "不满足使用门槛");
        }
        
        // 校验优惠券作用域
        if ("operator".equals(coupon.getScope()) && coupon.getOperatorId() != null) {
            ParkingLot lot = parkingLotMapper.selectById(reservation.getLotId());
            if (lot == null || !coupon.getOperatorId().equals(lot.getOperatorId())) {
                throw new BusinessException(ResultCode.FAILED, "优惠券不适用于该停车场");
            }
        }
        
        BigDecimal discount;
        if ("amount".equals(coupon.getType())) {
            // 金额券：直接减去面值
            discount = coupon.getValue();
        } else {
            // 折扣券：value 表示折扣百分比，如 10 表示优惠10%（即打9折）
            // 折扣金额 = 订单金额 * (折扣百分比 / 100)
            BigDecimal rate = coupon.getValue();
            discount = totalAmount.multiply(rate).divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
        }
        
        // 折扣不能超过订单金额
        if (discount.compareTo(totalAmount) > 0) {
            discount = totalAmount;
        }
        
        // 更新优惠券状态
        uc.setStatus("used");
        uc.setUsedAt(LocalDateTime.now());
        uc.setOrderNo(reservation.getOrderNo());
        userCouponMapper.updateById(uc);
        return discount;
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

    private String buildOrderNo() {
        return "RESV" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
}
