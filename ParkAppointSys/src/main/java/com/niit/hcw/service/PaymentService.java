package com.niit.hcw.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hcw.entity.*;
import java.math.BigDecimal;
import java.util.Map;

public interface PaymentService extends IService<Payment> {
    Payment payOrder(Long userId, String orderNo, String channel, BigDecimal amount, String callbackJson);

    String createAlipaySandboxPayUrl(Long userId, String orderNo, BigDecimal amount, String subject);

    String buildAlipaySandboxRedirectForm(String token);

    boolean handleAlipaySandboxNotify(Map<String, String> params);

    boolean handleAlipaySandboxReturn(Map<String, String> params);

    Reservation syncAlipaySandboxTrade(Long userId, String orderNo);
}
