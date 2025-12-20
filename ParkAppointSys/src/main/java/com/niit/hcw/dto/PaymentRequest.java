package com.niit.hcw.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class PaymentRequest {
    @NotBlank(message = "订单号不能为空")
    private String orderNo;

    @NotBlank(message = "支付渠道不能为空")
    private String channel; // wechat, alipay, balance

    @NotNull(message = "支付金额不能为空")
    private BigDecimal amount;

    private String subject;

    private String callbackJson;
}
