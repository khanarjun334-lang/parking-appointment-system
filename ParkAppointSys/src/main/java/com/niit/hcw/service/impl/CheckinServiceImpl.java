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
import java.math.BigDecimal;
import com.niit.hcw.mapper.ParkingLotMapper;
import com.niit.hcw.entity.ParkingLot;

@Service
public class CheckinServiceImpl extends ServiceImpl<CheckinMapper, Checkin> implements CheckinService {
    private final ReservationMapper reservationMapper;
    private final ParkingSpaceMapper parkingSpaceMapper;
    private final ParkingLotMapper parkingLotMapper;

    public CheckinServiceImpl(ReservationMapper reservationMapper, ParkingSpaceMapper parkingSpaceMapper, ParkingLotMapper parkingLotMapper) {
        this.reservationMapper = reservationMapper;
        this.parkingSpaceMapper = parkingSpaceMapper;
        this.parkingLotMapper = parkingLotMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Checkin entry(Long lotId, String vehiclePlate, Long reservationId, Long gateId, LocalDateTime entryTime, String entryImage) {
        Reservation reservation = null;
        if (reservationId != null) {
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
        c.setExitGateId(gateId);
        c.setExitTime(exitTime != null ? exitTime : LocalDateTime.now());
        c.setExitImage(exitImage);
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
}
