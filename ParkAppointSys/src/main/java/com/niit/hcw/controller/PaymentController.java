package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.niit.hcw.common.Result;
import com.niit.hcw.dto.PaymentRequest;
import cn.dev33.satoken.stp.StpUtil;

@RestController
@Tag(name = "PaymentController-支付接口", description = "支付记录与对账管理")
@RequestMapping("/payments")
public class PaymentController extends BaseController<PaymentService, Payment> {
    @PostMapping("/pay")
    @Operation(summary = "订单支付(模拟)", description = "校验金额并将预约订单置为已支付")
    public Result<Payment> pay(@RequestBody @Validated PaymentRequest req) {
        Long userId = StpUtil.getLoginIdAsLong();
        Payment payment = service.payOrder(userId, req.getOrderNo(), req.getChannel(), req.getAmount(), req.getCallbackJson());
        return Result.success(payment);
    }
}
