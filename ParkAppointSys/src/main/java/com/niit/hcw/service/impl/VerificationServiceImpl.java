package com.niit.hcw.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.niit.hcw.common.ResultCode;
import com.niit.hcw.dto.ExitFeePreviewVO;
import com.niit.hcw.dto.VerificationResultVO;
import com.niit.hcw.entity.*;
import com.niit.hcw.exception.BusinessException;
import com.niit.hcw.mapper.*;
import com.niit.hcw.service.VerificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 核销服务实现
 * Requirements: 1.1, 1.2, 1.3, 2.1, 2.2, 2.3, 3.1, 3.4, 4.1
 */
@Service
public class VerificationServiceImpl implements VerificationService {

    private final ReservationMapper reservationMapper;
    private final ParkingSpaceMapper parkingSpaceMapper;
    private final ParkingLotMapper parkingLotMapper;
    private final PricingRuleMapper pricingRuleMapper;
    private final PricingRuleItemMapper pricingRuleItemMapper;
    private final UserMapper userMapper;
    private final UserTransactionMapper userTransactionMapper;

    public VerificationServiceImpl(ReservationMapper reservationMapper,
                                   ParkingSpaceMapper parkingSpaceMapper,
                                   ParkingLotMapper parkingLotMapper,
                                   PricingRuleMapper pricingRuleMapper,
                                   PricingRuleItemMapper pricingRuleItemMapper,
                                   UserMapper userMapper,
                                   UserTransactionMapper userTransactionMapper) {
        this.reservationMapper = reservationMapper;
        this.parkingSpaceMapper = parkingSpaceMapper;
        this.parkingLotMapper = parkingLotMapper;
        this.pricingRuleMapper = pricingRuleMapper;
        this.pricingRuleItemMapper = pricingRuleItemMapper;
        this.userMapper = userMapper;
        this.userTransactionMapper = userTransactionMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public VerificationResultVO verifyEntry(String orderNo, Long operatorUserId) {
        // 1. 查询订单
        Reservation reservation = getReservationByOrderNo(orderNo);
        
        VerificationResultVO result = new VerificationResultVO();
        result.setOrderNo(orderNo);
        result.setVerificationType("entry");
        result.setVerifyTime(LocalDateTime.now());
        
        // 填充订单基本信息
        fillReservationInfo(result, reservation);
        
        // 2. 校验订单状态 - 只有 PAID 状态才能入场核销
        // Requirements: 1.1, 1.2
        if (!"PAID".equals(reservation.getStatus())) {
            result.setStatus("failed");
            result.setMessage("订单状态不允许入场核销，当前状态: " + reservation.getStatus() + "，允许状态: PAID");
            return result;
        }
        
        // 3. 更新订单状态为 active，记录实际入场时间
        // Requirements: 1.1, 1.3
        LocalDateTime now = LocalDateTime.now();
        LambdaUpdateWrapper<Reservation> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Reservation::getId, reservation.getId())
                .eq(Reservation::getStatus, "PAID")  // 乐观锁
                .set(Reservation::getStatus, "active")
                .set(Reservation::getActualEntryTime, now);
        
        int updated = reservationMapper.update(null, updateWrapper);
        if (updated == 0) {
            result.setStatus("failed");
            result.setMessage("入场核销失败，订单状态已变更");
            return result;
        }
        
        result.setStatus("success");
        result.setMessage("入场核销成功");
        result.setActualEntryTime(now);
        result.setOriginalAmount(reservation.getPayAmount());
        
        return result;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public VerificationResultVO verifyExit(String orderNo, Long operatorUserId) {
        // 1. 查询订单
        Reservation reservation = getReservationByOrderNo(orderNo);
        
        VerificationResultVO result = new VerificationResultVO();
        result.setOrderNo(orderNo);
        result.setVerificationType("exit");
        result.setVerifyTime(LocalDateTime.now());
        
        // 填充订单基本信息
        fillReservationInfo(result, reservation);
        
        // 2. 校验订单状态 - 只有 active 状态才能出场核销
        // Requirements: 2.1
        if (!"active".equals(reservation.getStatus())) {
            result.setStatus("failed");
            result.setMessage("订单状态不允许出场核销，当前状态: " + reservation.getStatus() + "，允许状态: active");
            return result;
        }
        
        LocalDateTime now = LocalDateTime.now();
        result.setActualEntryTime(reservation.getActualEntryTime());
        result.setActualExitTime(now);
        
        // 3. 计算费用差额
        // Requirements: 2.2, 3.1, 4.1
        BigDecimal refundAmount = calculateRefund(reservation, now);
        BigDecimal surchargeAmount = calculateSurcharge(reservation, now);
        
        result.setOriginalAmount(reservation.getPayAmount());
        result.setRefundAmount(refundAmount);
        result.setSurchargeAmount(surchargeAmount);
        
        // 计算最终金额
        BigDecimal finalAmount = reservation.getPayAmount()
                .subtract(refundAmount)
                .add(surchargeAmount);
        result.setFinalAmount(finalAmount);
        
        // 4. 获取用户余额
        User user = userMapper.selectById(reservation.getUserId());
        BigDecimal userBalance = user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO;
        result.setUserBalance(userBalance);
        
        // 5. 处理退款或补缴
        // Requirements: 3.2, 4.2, 4.3, 4.4
        if (surchargeAmount.compareTo(BigDecimal.ZERO) > 0) {
            // 需要补缴
            if (userBalance.compareTo(surchargeAmount) < 0) {
                // 余额不足
                result.setStatus("failed");
                result.setMessage("余额不足，需要充值后才能出场");
                result.setBalanceSufficient(false);
                result.setRechargeRequired(surchargeAmount.subtract(userBalance));
                return result;
            }
            
            // 扣款
            BigDecimal newBalance = userBalance.subtract(surchargeAmount);
            deductUserBalance(user, surchargeAmount, newBalance, orderNo, "超时补缴");
            result.setUserBalance(newBalance);
            result.setBalanceSufficient(true);
        } else if (refundAmount.compareTo(BigDecimal.ZERO) > 0) {
            // 需要退款
            BigDecimal newBalance = userBalance.add(refundAmount);
            refundUserBalance(user, refundAmount, newBalance, orderNo, "提前离场退款");
            result.setUserBalance(newBalance);
            result.setBalanceSufficient(true);
        } else {
            result.setBalanceSufficient(true);
        }
        
        // 6. 更新订单状态为 completed，记录实际出场时间和费用信息
        // Requirements: 2.2, 2.3
        LambdaUpdateWrapper<Reservation> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Reservation::getId, reservation.getId())
                .eq(Reservation::getStatus, "active")  // 乐观锁
                .set(Reservation::getStatus, "completed")
                .set(Reservation::getActualExitTime, now)
                .set(Reservation::getRefundAmount, refundAmount)
                .set(Reservation::getSurchargeAmount, surchargeAmount)
                .set(Reservation::getFinalAmount, finalAmount);
        
        int updated = reservationMapper.update(null, updateWrapper);
        if (updated == 0) {
            throw new BusinessException(ResultCode.FAILED, "出场核销失败，订单状态已变更");
        }
        
        // 7. 释放车位
        // Requirements: 2.3
        releaseSpace(reservation.getSpaceId(), reservation.getLotId());
        
        result.setStatus("success");
        result.setMessage("出场核销成功");
        
        return result;
    }


    @Override
    public ExitFeePreviewVO previewExitFee(String orderNo) {
        // 1. 查询订单
        Reservation reservation = getReservationByOrderNo(orderNo);
        
        ExitFeePreviewVO preview = new ExitFeePreviewVO();
        preview.setOrderNo(orderNo);
        preview.setReservedStartTime(reservation.getStartTime());
        preview.setReservedEndTime(reservation.getEndTime());
        preview.setActualEntryTime(reservation.getActualEntryTime());
        preview.setVehiclePlate(reservation.getVehiclePlate());
        
        // 获取停车场和车位信息
        ParkingLot lot = parkingLotMapper.selectById(reservation.getLotId());
        if (lot != null) {
            preview.setLotName(lot.getName());
        }
        ParkingSpace space = parkingSpaceMapper.selectById(reservation.getSpaceId());
        if (space != null) {
            preview.setSpaceCode(space.getCode());
        }
        
        LocalDateTime now = LocalDateTime.now();
        preview.setCurrentTime(now);
        
        // 2. 计算时长
        long reservedMinutes = Duration.between(reservation.getStartTime(), reservation.getEndTime()).toMinutes();
        preview.setReservedMinutes(reservedMinutes);
        
        // 实际时长从入场时间到当前时间
        LocalDateTime entryTime = reservation.getActualEntryTime() != null 
                ? reservation.getActualEntryTime() 
                : reservation.getStartTime();
        long actualMinutes = Duration.between(entryTime, now).toMinutes();
        preview.setActualMinutes(actualMinutes);
        
        // 差异时长（正=超时，负=提前）
        long diffMinutes = actualMinutes - reservedMinutes;
        preview.setDiffMinutes(diffMinutes);
        
        // 3. 计算费用
        BigDecimal originalAmount = reservation.getPayAmount();
        preview.setOriginalAmount(originalAmount);
        
        BigDecimal refundAmount = calculateRefund(reservation, now);
        BigDecimal surchargeAmount = calculateSurcharge(reservation, now);
        
        preview.setRefundAmount(refundAmount);
        preview.setSurchargeAmount(surchargeAmount);
        
        // 调整金额（正=补缴，负=退款）
        BigDecimal adjustAmount = surchargeAmount.subtract(refundAmount);
        preview.setAdjustAmount(adjustAmount);
        
        // 最终金额
        BigDecimal finalAmount = originalAmount.add(adjustAmount);
        preview.setFinalAmount(finalAmount);
        
        // 4. 获取用户余额
        User user = userMapper.selectById(reservation.getUserId());
        BigDecimal userBalance = user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO;
        preview.setUserBalance(userBalance);
        
        // 5. 判断是否需要充值
        if (surchargeAmount.compareTo(BigDecimal.ZERO) > 0 && userBalance.compareTo(surchargeAmount) < 0) {
            preview.setNeedRecharge(true);
            preview.setRechargeAmount(surchargeAmount.subtract(userBalance));
        } else {
            preview.setNeedRecharge(false);
            preview.setRechargeAmount(BigDecimal.ZERO);
        }
        
        return preview;
    }


    @Override
    public BigDecimal calculateRefund(Reservation reservation, LocalDateTime actualExitTime) {
        // 如果实际出场时间在预约结束时间之后，没有退款
        if (actualExitTime.isAfter(reservation.getEndTime()) || actualExitTime.isEqual(reservation.getEndTime())) {
            return BigDecimal.ZERO;
        }
        
        // 计算未使用的时长（分钟）
        long unusedMinutes = Duration.between(actualExitTime, reservation.getEndTime()).toMinutes();
        if (unusedMinutes <= 0) {
            return BigDecimal.ZERO;
        }
        
        // 使用相同的计费规则计算退款金额
        // Requirements: 3.4
        BigDecimal refundAmount = calculateFeeForDuration(reservation.getLotId(), unusedMinutes, actualExitTime);
        
        // 退款金额不能超过原订单金额
        if (refundAmount.compareTo(reservation.getPayAmount()) > 0) {
            refundAmount = reservation.getPayAmount();
        }
        
        return refundAmount;
    }

    @Override
    public BigDecimal calculateSurcharge(Reservation reservation, LocalDateTime actualExitTime) {
        // 如果实际出场时间在预约结束时间之前或相等，没有补缴
        if (actualExitTime.isBefore(reservation.getEndTime()) || actualExitTime.isEqual(reservation.getEndTime())) {
            return BigDecimal.ZERO;
        }
        
        // 计算超时时长（分钟）
        long overtimeMinutes = Duration.between(reservation.getEndTime(), actualExitTime).toMinutes();
        if (overtimeMinutes <= 0) {
            return BigDecimal.ZERO;
        }
        
        // 使用相同的计费规则计算补缴金额
        // Requirements: 4.1
        return calculateFeeForDuration(reservation.getLotId(), overtimeMinutes, reservation.getEndTime());
    }

    /**
     * 根据时长计算费用
     * 使用停车场的计费规则
     */
    private BigDecimal calculateFeeForDuration(Long lotId, long minutes, LocalDateTime startTime) {
        if (minutes <= 0) {
            return BigDecimal.ZERO;
        }
        
        // 获取计费规则
        PricingRule rule = pricingRuleMapper.selectOne(new LambdaQueryWrapper<PricingRule>()
                .eq(PricingRule::getLotId, lotId)
                .eq(PricingRule::getIsDefault, 1)
                .orderByDesc(PricingRule::getPriority)
                .last("limit 1"));
        
        if (rule == null || rule.getUnitPrice() == null) {
            return BigDecimal.ZERO;
        }
        
        // 获取时段倍率规则
        List<PricingRuleItem> items = pricingRuleItemMapper.selectList(
                new LambdaQueryWrapper<PricingRuleItem>()
                        .eq(PricingRuleItem::getRuleId, rule.getId()));
        
        int unitMinutes = rule.getUnitMinutes() != null ? Math.max(1, rule.getUnitMinutes()) : 60;
        
        // 计算需要收费的时间段数量（向上取整）
        int periods = (int) ((minutes + unitMinutes - 1) / unitMinutes);
        
        BigDecimal totalFee = BigDecimal.ZERO;
        
        if (items != null && !items.isEmpty()) {
            // 有时段倍率规则，逐个时段计算
            LocalDateTime cursor = startTime;
            for (int i = 0; i < periods; i++) {
                double multiplier = resolveMultiplier(cursor, items);
                BigDecimal unitPrice = rule.getUnitPrice().multiply(BigDecimal.valueOf(multiplier));
                totalFee = totalFee.add(unitPrice);
                cursor = cursor.plusMinutes(unitMinutes);
            }
        } else {
            // 没有时段规则，直接计算
            totalFee = rule.getUnitPrice().multiply(BigDecimal.valueOf(periods));
        }
        
        return totalFee.setScale(2, RoundingMode.HALF_UP);
    }


    /**
     * 解析时段倍率
     */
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
                if (dt.toLocalTime().compareTo(it.getStartHour()) >= 0 
                        && dt.toLocalTime().compareTo(it.getEndHour()) <= 0) {
                    BigDecimal m = it.getPriceMultiplier();
                    return m == null ? 1.0 : m.doubleValue();
                }
            }
        }
        return 1.0;
    }

    /**
     * 根据订单号查询订单
     */
    private Reservation getReservationByOrderNo(String orderNo) {
        Reservation reservation = reservationMapper.selectOne(
                new LambdaQueryWrapper<Reservation>()
                        .eq(Reservation::getOrderNo, orderNo));
        
        if (reservation == null) {
            throw new BusinessException(ResultCode.FAILED, "订单不存在");
        }
        
        return reservation;
    }

    /**
     * 填充订单基本信息到结果VO
     */
    private void fillReservationInfo(VerificationResultVO result, Reservation reservation) {
        result.setVehiclePlate(reservation.getVehiclePlate());
        result.setReservedStartTime(reservation.getStartTime());
        result.setReservedEndTime(reservation.getEndTime());
        
        // 获取停车场名称
        ParkingLot lot = parkingLotMapper.selectById(reservation.getLotId());
        if (lot != null) {
            result.setLotName(lot.getName());
        }
        
        // 获取车位编号
        ParkingSpace space = parkingSpaceMapper.selectById(reservation.getSpaceId());
        if (space != null) {
            result.setSpaceCode(space.getCode());
        }
    }

    /**
     * 扣减用户余额（超时补缴）
     * Requirements: 4.3, 4.5
     */
    private void deductUserBalance(User user, BigDecimal amount, BigDecimal newBalance, 
                                   String orderNo, String remark) {
        BigDecimal balanceBefore = user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO;
        
        // 更新用户余额
        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, user.getId())
                .set(User::getBalance, newBalance);
        userMapper.update(null, updateWrapper);
        
        // 创建交易记录
        UserTransaction transaction = new UserTransaction();
        transaction.setUserId(user.getId());
        transaction.setTransType("surcharge");
        transaction.setAmount(amount.negate());  // 扣款为负数
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(newBalance);
        transaction.setOrderNo(orderNo);
        transaction.setRemark(remark);
        userTransactionMapper.insert(transaction);
    }

    /**
     * 退款到用户余额（提前离场）
     * Requirements: 3.2, 3.3
     */
    private void refundUserBalance(User user, BigDecimal amount, BigDecimal newBalance, 
                                   String orderNo, String remark) {
        BigDecimal balanceBefore = user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO;
        
        // 更新用户余额
        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, user.getId())
                .set(User::getBalance, newBalance);
        userMapper.update(null, updateWrapper);
        
        // 创建交易记录
        UserTransaction transaction = new UserTransaction();
        transaction.setUserId(user.getId());
        transaction.setTransType("refund");
        transaction.setAmount(amount);  // 退款为正数
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(newBalance);
        transaction.setOrderNo(orderNo);
        transaction.setRemark(remark);
        userTransactionMapper.insert(transaction);
    }

    /**
     * 释放车位
     * Requirements: 2.3
     */
    private void releaseSpace(Long spaceId, Long lotId) {
        if (spaceId == null) {
            return;
        }
        
        // 更新车位状态为可用
        LambdaUpdateWrapper<ParkingSpace> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ParkingSpace::getId, spaceId)
                .set(ParkingSpace::getStatus, "available");
        parkingSpaceMapper.update(null, updateWrapper);
        
        // 更新停车场可用车位数
        if (lotId != null) {
            Long availableCount = parkingSpaceMapper.selectCount(
                    new LambdaQueryWrapper<ParkingSpace>()
                            .eq(ParkingSpace::getLotId, lotId)
                            .eq(ParkingSpace::getStatus, "available"));
            
            LambdaUpdateWrapper<ParkingLot> lotUpdateWrapper = new LambdaUpdateWrapper<>();
            lotUpdateWrapper.eq(ParkingLot::getId, lotId)
                    .set(ParkingLot::getAvailableSpaces, availableCount != null ? availableCount.intValue() : 0);
            parkingLotMapper.update(null, lotUpdateWrapper);
        }
    }
}
