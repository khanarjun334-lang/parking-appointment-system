package com.niit.hcw.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hcw.entity.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;

public interface CheckinService extends IService<Checkin> {
    Checkin entry(Long lotId, String vehiclePlate, Long reservationId, Long gateId, LocalDateTime entryTime, String entryImage);
    Checkin exit(Long checkinId, Long gateId, LocalDateTime exitTime, String exitImage, BigDecimal parkingFee);
}
