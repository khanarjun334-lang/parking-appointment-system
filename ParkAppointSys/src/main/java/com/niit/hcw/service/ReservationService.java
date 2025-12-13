package com.niit.hcw.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hcw.entity.Reservation;
import com.niit.hcw.dto.ReservationCreateRequest;

public interface ReservationService extends IService<Reservation> {
    Reservation placeOrder(Long userId, ReservationCreateRequest req);
    Boolean cancel(Long userId, String orderNo, String reason);
}
