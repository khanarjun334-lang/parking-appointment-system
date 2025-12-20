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
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class PaymentServiceImpl extends ServiceImpl<PaymentMapper, Payment> implements PaymentService {

    private final ReservationMapper reservationMapper;

    public PaymentServiceImpl(ReservationMapper reservationMapper) {
        this.reservationMapper = reservationMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Payment payOrder(Long userId, String orderNo, String channel, BigDecimal amount, String callbackJson) {
        Reservation reservation = reservationMapper.selectOne(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getOrderNo, orderNo));
        if (reservation == null) {
            throw new BusinessException(ResultCode.FAILED, "订单不存在");
        }
        if (userId != null && reservation.getUserId() != null && !userId.equals(reservation.getUserId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "禁止支付他人订单");
        }
        if (!"PENDING".equals(reservation.getStatus())) {
            throw new BusinessException(ResultCode.FAILED, "订单当前状态不可支付");
        }
        if (amount == null || reservation.getPayAmount() == null || amount.compareTo(reservation.getPayAmount()) < 0) {
            throw new BusinessException(ResultCode.FAILED, "支付金额不足");
        }

        Payment payment = new Payment();
        payment.setOrderNo(orderNo);
        payment.setChannel(channel);
        payment.setAmount(amount);
        payment.setStatus("SUCCESS");
        payment.setPaidAt(LocalDateTime.now());
        payment.setCallbackJson(callbackJson);
        this.save(payment);

        reservation.setStatus("PAID");
        reservation.setPayChannel(channel);
        reservation.setPayTime(payment.getPaidAt());
        reservationMapper.updateById(reservation);

        return payment;
    }
}
