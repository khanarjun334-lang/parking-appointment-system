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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.Map;
import java.util.HashMap;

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

    @PostMapping("/alipay/sandbox/create")
    @Operation(summary = "支付宝沙箱-创建支付链接", description = "生成可在浏览器打开的沙箱支付跳转URL")
    public Result<String> alipaySandboxCreate(@RequestBody @Validated PaymentRequest req) {
        Long userId = StpUtil.getLoginIdAsLong();
        String url = service.createAlipaySandboxPayUrl(userId, req.getOrderNo(), req.getAmount(), req.getSubject());
        return Result.success(url);
    }

    @GetMapping(value = "/alipay/sandbox/redirect", produces = "text/html;charset=UTF-8")
    @Operation(summary = "支付宝沙箱-跳转页", description = "返回自动提交表单，跳转到支付宝沙箱收银台")
    public String alipaySandboxRedirect(@RequestParam String token) {
        return service.buildAlipaySandboxRedirectForm(token);
    }

    @PostMapping("/alipay/sandbox/notify")
    @Operation(summary = "支付宝沙箱-异步通知", description = "接收支付宝沙箱回调并落库")
    public String alipaySandboxNotify(@RequestParam Map<String, String> params) {
        boolean ok = service.handleAlipaySandboxNotify(params);
        return ok ? "success" : "failure";
    }

    @GetMapping(value = "/alipay/sandbox/return", produces = "text/html;charset=UTF-8")
    @Operation(summary = "支付宝沙箱-同步返回", description = "支付宝页面跳转返回(用于本地演示时补偿更新订单状态)")
    public String alipaySandboxReturn(@RequestParam Map<String, String> params) {
        boolean handled = false;
        try {
            handled = service.handleAlipaySandboxReturn(params);
        } catch (Exception ignored) {}
        String orderNo = params.get("out_trade_no");
        String tradeNo = params.get("trade_no");
        String status = params.get("trade_status");
        return "<!doctype html><html><head><meta charset=\"utf-8\"/><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"/><link rel=\"icon\" href=\"data:,\"/></head><body style=\"font-family:Arial,sans-serif;max-width:720px;margin:40px auto;padding:0 16px;\">"
                + "<h2>支付返回</h2>"
                + "<div>订单号：" + (orderNo == null ? "" : escapeHtml(orderNo)) + "</div>"
                + "<div>交易号：" + (tradeNo == null ? "" : escapeHtml(tradeNo)) + "</div>"
                + "<div>状态：" + (status == null ? "" : escapeHtml(status)) + "</div>"
                + "<div>落库：" + (handled ? "success" : "skip") + "</div>"
                + "</body></html>";
    }

    @GetMapping("/alipay/sandbox/sync")
    @Operation(summary = "支付宝沙箱-主动同步订单状态", description = "通过 alipay.trade.query 查询并同步订单状态")
    public Result<Map<String, Object>> alipaySandboxSync(@RequestParam String orderNo) {
        Long userId = StpUtil.getLoginIdAsLong();
        Reservation reservation = service.syncAlipaySandboxTrade(userId, orderNo);
        Map<String, Object> out = new HashMap<>();
        out.put("reservation", reservation);
        out.put("status", reservation == null ? null : reservation.getStatus());
        return Result.success(out);
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
