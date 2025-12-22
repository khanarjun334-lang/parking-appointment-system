package com.niit.hcw.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hcw.entity.ParkingSpace;
import com.niit.hcw.entity.Reservation;
import com.niit.hcw.entity.ReservationSlot;
import com.niit.hcw.mapper.ParkingSpaceMapper;
import com.niit.hcw.mapper.ReservationMapper;
import com.niit.hcw.mapper.ReservationSlotMapper;
import com.niit.hcw.mapper.ParkingLotMapper;
import com.niit.hcw.entity.ParkingLot;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ReservationTimeoutTask {

    private final ReservationMapper reservationMapper;
    private final ReservationSlotMapper reservationSlotMapper;
    private final ParkingSpaceMapper parkingSpaceMapper;
    private final ParkingLotMapper parkingLotMapper;

    @Value("${reservation.payment-timeout-minutes:15}")
    private int paymentTimeoutMinutes;

    public ReservationTimeoutTask(ReservationMapper reservationMapper,
                                  ReservationSlotMapper reservationSlotMapper,
                                  ParkingSpaceMapper parkingSpaceMapper,
                                  ParkingLotMapper parkingLotMapper) {
        this.reservationMapper = reservationMapper;
        this.reservationSlotMapper = reservationSlotMapper;
        this.parkingSpaceMapper = parkingSpaceMapper;
        this.parkingLotMapper = parkingLotMapper;
    }

    @Scheduled(fixedDelay = 60000)
    public void cancelUnpaidTimeout() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(paymentTimeoutMinutes);
        List<Reservation> list = reservationMapper.selectList(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getStatus, "PENDING")
                .lt(Reservation::getCreatedAt, threshold));
        for (Reservation r : list) {
            r.setStatus("timeout");
            reservationMapper.updateById(r);
            reservationSlotMapper.delete(new LambdaQueryWrapper<ReservationSlot>()
                    .eq(ReservationSlot::getReservationId, r.getId()));
            if (r.getSpaceId() != null) {
                ParkingSpace update = new ParkingSpace();
                update.setId(r.getSpaceId());
                update.setStatus("available");
                parkingSpaceMapper.updateById(update);
                Long c = parkingSpaceMapper.selectCount(new LambdaQueryWrapper<ParkingSpace>()
                        .eq(ParkingSpace::getLotId, r.getLotId())
                        .eq(ParkingSpace::getStatus, "available"));
                ParkingLot lotUpdate = new ParkingLot();
                lotUpdate.setId(r.getLotId());
                lotUpdate.setAvailableSpaces(c == null ? 0 : c.intValue());
                parkingLotMapper.updateById(lotUpdate);
            }
        }

        LocalDateTime now = LocalDateTime.now();
        List<Reservation> paidExpired = reservationMapper.selectList(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getStatus, "PAID")
                .lt(Reservation::getEndTime, now));
        for (Reservation r : paidExpired) {
            r.setStatus("completed");
            reservationMapper.updateById(r);
            reservationSlotMapper.delete(new LambdaQueryWrapper<ReservationSlot>()
                    .eq(ReservationSlot::getReservationId, r.getId()));
            if (r.getSpaceId() != null) {
                ParkingSpace update = new ParkingSpace();
                update.setId(r.getSpaceId());
                update.setStatus("available");
                parkingSpaceMapper.updateById(update);
                Long c = parkingSpaceMapper.selectCount(new LambdaQueryWrapper<ParkingSpace>()
                        .eq(ParkingSpace::getLotId, r.getLotId())
                        .eq(ParkingSpace::getStatus, "available"));
                ParkingLot lotUpdate = new ParkingLot();
                lotUpdate.setId(r.getLotId());
                lotUpdate.setAvailableSpaces(c == null ? 0 : c.intValue());
                parkingLotMapper.updateById(lotUpdate);
            }
        }
    }
}
