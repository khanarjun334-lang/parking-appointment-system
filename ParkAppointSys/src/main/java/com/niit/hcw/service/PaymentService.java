package com.niit.hcw.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hcw.entity.*;
import java.math.BigDecimal;

public interface PaymentService extends IService<Payment> {
    Payment payOrder(Long userId, String orderNo, String channel, BigDecimal amount, String callbackJson);
}
