package com.niit.hcw.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.niit.hcw.entity.*;
import com.niit.hcw.mapper.*;
import com.niit.hcw.service.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hcw.common.ResultCode;
import com.niit.hcw.exception.BusinessException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.RSAPrivateCrtKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.LocalDateTime;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.math.BigInteger;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.Arrays;

@Service
public class PaymentServiceImpl extends ServiceImpl<PaymentMapper, Payment> implements PaymentService {

    private final ReservationMapper reservationMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final AccountService accountService;
    private final ParkingLotMapper parkingLotMapper;

    @Value("${alipay.sandbox.app-id:}")
    private String alipaySandboxAppId;

    @Value("${alipay.sandbox.private-key:}")
    private String alipaySandboxPrivateKey;

    @Value("${alipay.sandbox.alipay-public-key:}")
    private String alipaySandboxPublicKey;

    @Value("${alipay.sandbox.notify-url:}")
    private String alipaySandboxNotifyUrl;

    @Value("${alipay.sandbox.return-url:}")
    private String alipaySandboxReturnUrl;

    @Value("${alipay.sandbox.redirect-base-url:http://localhost:8080/api/payments/alipay/sandbox/redirect}")
    private String alipaySandboxRedirectBaseUrl;

    @Value("${alipay.sandbox.seller-id:}")
    private String alipaySandboxSellerId;

    private static final String ALIPAY_SANDBOX_GATEWAY = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";
    private static final String PAY_TOKEN_KEY_PREFIX = "alipay:sandbox:paytoken:";
    private static final DateTimeFormatter ALIPAY_TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public PaymentServiceImpl(ReservationMapper reservationMapper, StringRedisTemplate stringRedisTemplate, 
                              ObjectMapper objectMapper, AccountService accountService,
                              ParkingLotMapper parkingLotMapper) {
        this.reservationMapper = reservationMapper;
        this.stringRedisTemplate = stringRedisTemplate;
        this.objectMapper = objectMapper;
        this.accountService = accountService;
        this.parkingLotMapper = parkingLotMapper;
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
            throw new BusinessException(ResultCode.FAILED, buildReservationNotPayableMessage(reservation));
        }
        if (amount == null || reservation.getPayAmount() == null || amount.compareTo(reservation.getPayAmount()) < 0) {
            throw new BusinessException(ResultCode.FAILED, "支付金额不足");
        }

        Payment payment = this.getOne(new LambdaQueryWrapper<Payment>().eq(Payment::getOrderNo, orderNo));
        if (payment == null) {
            payment = new Payment();
            payment.setOrderNo(orderNo);
        }
        payment.setChannel(channel);
        payment.setAmount(amount);
        payment.setStatus("SUCCESS");
        payment.setPaidAt(LocalDateTime.now());
        payment.setCallbackJson(callbackJson);
        if (payment.getId() == null) {
            this.save(payment);
        } else {
            this.updateById(payment);
        }

        reservation.setStatus("PAID");
        reservation.setPayChannel(channel);
        reservation.setPayTime(payment.getPaidAt());
        reservationMapper.updateById(reservation);

        // 支付成功后，将资金入账到平台账户并记录交易流水
        // Requirements: 4.1, 4.2, 4.3, 4.4
        creditPlatformAccountForPayment(reservation, amount);

        return payment;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createAlipaySandboxPayUrl(Long userId, String orderNo, BigDecimal amount, String subject) {
        ensureAlipaySandboxConfigured();
        Reservation reservation = reservationMapper.selectOne(new LambdaQueryWrapper<Reservation>().eq(Reservation::getOrderNo, orderNo));
        if (reservation == null) {
            throw new BusinessException(ResultCode.FAILED, "订单不存在");
        }
        if (userId != null && reservation.getUserId() != null && !userId.equals(reservation.getUserId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "禁止支付他人订单");
        }
        if (!"PENDING".equals(reservation.getStatus())) {
            throw new BusinessException(ResultCode.FAILED, buildReservationNotPayableMessage(reservation));
        }
        if (amount == null || reservation.getPayAmount() == null || amount.compareTo(reservation.getPayAmount()) < 0) {
            throw new BusinessException(ResultCode.FAILED, "支付金额不足");
        }
        ensureInitPayment(orderNo, reservation.getPayAmount(), "alipay");

        String token = UUID.randomUUID().toString().replace("-", "");
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("orderNo", orderNo);
        payload.put("subject", subject);
        String json;
        try {
            json = objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            throw new BusinessException(ResultCode.FAILED, "生成支付链接失败");
        }
        stringRedisTemplate.opsForValue().set(PAY_TOKEN_KEY_PREFIX + token, json, Duration.ofMinutes(10));
        return alipaySandboxRedirectBaseUrl + "?token=" + token;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String buildAlipaySandboxRedirectForm(String token) {
        ensureAlipaySandboxConfigured();
        if (token == null || token.trim().isEmpty()) {
            throw new BusinessException(ResultCode.FAILED, "token不能为空");
        }
        String json = stringRedisTemplate.opsForValue().get(PAY_TOKEN_KEY_PREFIX + token);
        if (json == null || json.trim().isEmpty()) {
            throw new BusinessException(ResultCode.FAILED, "token无效或已过期");
        }
        Map<String, Object> payload;
        try {
            payload = objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            throw new BusinessException(ResultCode.FAILED, "token解析失败");
        }
        String orderNo = payload.get("orderNo") == null ? null : String.valueOf(payload.get("orderNo"));
        String subject = payload.get("subject") == null ? null : String.valueOf(payload.get("subject"));
        if (orderNo == null || orderNo.trim().isEmpty()) {
            throw new BusinessException(ResultCode.FAILED, "订单号缺失");
        }
        Reservation reservation = reservationMapper.selectOne(new LambdaQueryWrapper<Reservation>().eq(Reservation::getOrderNo, orderNo));
        if (reservation == null) {
            throw new BusinessException(ResultCode.FAILED, "订单不存在");
        }
        if (!"PENDING".equals(reservation.getStatus())) {
            return "<!doctype html><html><head><meta charset=\"utf-8\"/><link rel=\"icon\" href=\"data:,\"/></head><body>"
                    + escapeHtml(buildReservationNotPayableMessage(reservation))
                    + "</body></html>";
        }
        BigDecimal payAmount = reservation.getPayAmount() == null ? BigDecimal.ZERO : reservation.getPayAmount();
        ensureInitPayment(orderNo, payAmount, "alipay");
        if (payAmount.compareTo(BigDecimal.ZERO) <= 0) {
            payOrder(reservation.getUserId(), orderNo, "alipay", payAmount, "{\"autoPaid\":true}");
            return "<!doctype html><html><head><meta charset=\"utf-8\"/><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"/><link rel=\"icon\" href=\"data:,\"/></head><body style=\"font-family:Arial,sans-serif;max-width:720px;margin:40px auto;padding:0 16px;\">"
                    + "<h2>支付成功</h2>"
                    + "<div>订单号：" + escapeHtml(orderNo) + "</div>"
                    + "<div>金额：0.00（无需支付，已自动完成）</div>"
                    + "</body></html>";
        }
        String realSubject = (subject == null || subject.trim().isEmpty()) ? ("停车预约订单" + orderNo) : subject;
        return buildAlipayPagePayForm(orderNo, payAmount, realSubject);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleAlipaySandboxNotify(Map<String, String> params) {
        ensureAlipaySandboxConfigured();
        if (params == null || params.isEmpty()) {
            return false;
        }
        String sign = params.get("sign");
        String outTradeNo = params.get("out_trade_no");
        String tradeNo = params.get("trade_no");
        String tradeStatus = params.get("trade_status");
        String totalAmountStr = params.get("total_amount");
        String appId = params.get("app_id");

        if (sign == null || outTradeNo == null || tradeStatus == null) {
            return false;
        }
        if (appId != null && !alipaySandboxAppId.equals(appId)) {
            return false;
        }
        if (!verifyAlipaySign(params, sign)) {
            return false;
        }
        return applyAlipaySandboxTradeResult(outTradeNo, tradeNo, tradeStatus, totalAmountStr, params);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleAlipaySandboxReturn(Map<String, String> params) {
        ensureAlipaySandboxConfigured();
        if (params == null || params.isEmpty()) {
            return false;
        }
        String sign = params.get("sign");
        String outTradeNo = params.get("out_trade_no");
        String tradeNo = params.get("trade_no");
        String totalAmountStr = params.get("total_amount");
        String appId = params.get("app_id");
        if (sign == null || outTradeNo == null) {
            return false;
        }
        if (appId != null && !alipaySandboxAppId.equals(appId)) {
            return false;
        }
        if (!verifyAlipaySign(params, sign)) {
            return false;
        }

        Map<String, String> merged = new LinkedHashMap<>();
        merged.putAll(params);
        String tradeStatus = params.get("trade_status");
        if (isBlank(tradeStatus)) {
            Map<String, String> q = queryAlipayTrade(outTradeNo, tradeNo);
            if (q == null || isBlank(q.get("trade_status"))) {
                return false;
            }
            if (!isBlank(q.get("trade_no"))) {
                merged.put("trade_no", q.get("trade_no"));
                params.put("trade_no", q.get("trade_no"));
                tradeNo = q.get("trade_no");
            }
            if (!isBlank(q.get("trade_status"))) {
                merged.put("trade_status", q.get("trade_status"));
                params.put("trade_status", q.get("trade_status"));
                tradeStatus = q.get("trade_status");
            }
            if (!isBlank(q.get("total_amount"))) {
                merged.put("total_amount", q.get("total_amount"));
                params.put("total_amount", q.get("total_amount"));
                totalAmountStr = q.get("total_amount");
            }
        }
        return applyAlipaySandboxTradeResult(outTradeNo, tradeNo, tradeStatus, totalAmountStr, merged);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Reservation syncAlipaySandboxTrade(Long userId, String orderNo) {
        ensureAlipaySandboxConfigured();
        if (isBlank(orderNo)) {
            throw new BusinessException(ResultCode.FAILED, "订单号不能为空");
        }
        Reservation reservation = reservationMapper.selectOne(new LambdaQueryWrapper<Reservation>().eq(Reservation::getOrderNo, orderNo));
        if (reservation == null) {
            return null;
        }
        if (userId != null && reservation.getUserId() != null && !userId.equals(reservation.getUserId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "禁止同步他人订单");
        }
        if (!"PENDING".equals(reservation.getStatus())) {
            return reservation;
        }
        Map<String, String> q = queryAlipayTrade(orderNo, null);
        if (q == null || isBlank(q.get("trade_status"))) {
            return reservation;
        }
        applyAlipaySandboxTradeResult(orderNo, q.get("trade_no"), q.get("trade_status"), q.get("total_amount"), q);
        return reservationMapper.selectOne(new LambdaQueryWrapper<Reservation>().eq(Reservation::getOrderNo, orderNo));
    }

    private void ensureAlipaySandboxConfigured() {
        if (isBlank(alipaySandboxAppId) || isBlank(alipaySandboxPrivateKey) || isBlank(alipaySandboxPublicKey)
                || isPlaceholder(alipaySandboxAppId) || isPlaceholder(alipaySandboxPrivateKey) || isPlaceholder(alipaySandboxPublicKey)) {
            throw new BusinessException(ResultCode.FAILED, "支付宝沙箱未配置，请设置 alipay.sandbox.app-id/private-key/alipay-public-key");
        }
        String appId = alipaySandboxAppId.trim();
        if (!appId.matches("^\\d{16}$") || !appId.startsWith("9021")) {
            throw new BusinessException(ResultCode.FAILED, "支付宝沙箱AppId无效，请检查 alipay.sandbox.app-id（应为以9021开头的16位数字）");
        }
        try {
            loadPrivateKey(alipaySandboxPrivateKey);
        } catch (Exception e) {
            throw new BusinessException(ResultCode.FAILED, "支付宝沙箱应用私钥不可解析，请检查 alipay.sandbox.private-key");
        }
        try {
            loadPublicKey(alipaySandboxPublicKey);
        } catch (Exception e) {
            throw new BusinessException(ResultCode.FAILED, "支付宝沙箱支付宝公钥不可解析，请检查 alipay.sandbox.alipay-public-key");
        }
    }

    private boolean applyAlipaySandboxTradeResult(String outTradeNo, String tradeNo, String tradeStatus, String totalAmountStr, Map<String, String> rawParams) {
        if (isBlank(outTradeNo) || isBlank(tradeStatus)) {
            return false;
        }
        Reservation reservation = reservationMapper.selectOne(new LambdaQueryWrapper<Reservation>().eq(Reservation::getOrderNo, outTradeNo));
        if (reservation == null) {
            return false;
        }

        BigDecimal totalAmount = null;
        try {
            if (!isBlank(totalAmountStr)) {
                totalAmount = new BigDecimal(totalAmountStr.trim());
            }
        } catch (Exception ignored) {}

        if (totalAmount != null && reservation.getPayAmount() != null && totalAmount.compareTo(reservation.getPayAmount()) < 0) {
            return false;
        }

        String callbackJson;
        try {
            callbackJson = objectMapper.writeValueAsString(rawParams == null ? new LinkedHashMap<>() : rawParams);
        } catch (Exception e) {
            callbackJson = "{}";
        }

        if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
            LocalDateTime paidAt = LocalDateTime.now();
            Payment existing = this.getOne(new LambdaQueryWrapper<Payment>().eq(Payment::getOrderNo, outTradeNo));
            if (existing == null) {
                Payment payment = new Payment();
                payment.setOrderNo(outTradeNo);
                payment.setTransId(tradeNo);
                payment.setChannel("alipay");
                payment.setAmount(reservation.getPayAmount() == null ? (totalAmount == null ? BigDecimal.ZERO : totalAmount) : reservation.getPayAmount());
                payment.setStatus("SUCCESS");
                payment.setPaidAt(paidAt);
                payment.setCallbackJson(callbackJson);
                this.save(payment);
            } else if (!"SUCCESS".equals(existing.getStatus())) {
                existing.setTransId(tradeNo);
                existing.setChannel("alipay");
                existing.setAmount(reservation.getPayAmount() == null ? (totalAmount == null ? existing.getAmount() : totalAmount) : reservation.getPayAmount());
                existing.setStatus("SUCCESS");
                existing.setPaidAt(paidAt);
                existing.setCallbackJson(callbackJson);
                this.updateById(existing);
            }

            if ("PENDING".equals(reservation.getStatus())) {
                reservation.setStatus("PAID");
                reservation.setPayChannel("alipay");
                reservation.setPayTime(paidAt);
                reservationMapper.updateById(reservation);
                
                // 支付成功后，将资金入账到平台账户并记录交易流水
                // Requirements: 4.1, 4.2, 4.3, 4.4
                BigDecimal payAmount = reservation.getPayAmount() == null ? 
                        (totalAmount == null ? BigDecimal.ZERO : totalAmount) : reservation.getPayAmount();
                if (payAmount.compareTo(BigDecimal.ZERO) > 0) {
                    creditPlatformAccountForPayment(reservation, payAmount);
                }
            }
            return true;
        }

        Payment p = this.getOne(new LambdaQueryWrapper<Payment>().eq(Payment::getOrderNo, outTradeNo));
        if (p != null && !"SUCCESS".equals(p.getStatus())) {
            p.setTransId(tradeNo);
            p.setChannel("alipay");
            p.setStatus("FAILED");
            p.setCallbackJson(callbackJson);
            this.updateById(p);
        }
        return true;
    }

    private Map<String, String> queryAlipayTrade(String outTradeNo, String tradeNo) {
        Map<String, String> biz = new LinkedHashMap<>();
        if (!isBlank(outTradeNo)) {
            biz.put("out_trade_no", outTradeNo);
        }
        if (!isBlank(tradeNo)) {
            biz.put("trade_no", tradeNo);
        }
        String bizContent;
        try {
            bizContent = objectMapper.writeValueAsString(biz);
        } catch (Exception e) {
            return null;
        }

        Map<String, String> params = new TreeMap<>();
        params.put("app_id", alipaySandboxAppId);
        params.put("method", "alipay.trade.query");
        params.put("format", "JSON");
        params.put("charset", "utf-8");
        params.put("sign_type", "RSA2");
        params.put("timestamp", LocalDateTime.now().format(ALIPAY_TS_FMT));
        params.put("version", "1.0");
        params.put("biz_content", bizContent);
        String signContent = buildSignContent(params);
        String sign;
        try {
            sign = rsa2Sign(signContent, alipaySandboxPrivateKey);
        } catch (Exception e) {
            return null;
        }
        params.put("sign", sign);

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        for (Map.Entry<String, String> e : params.entrySet()) {
            if (e.getKey() == null || e.getValue() == null) continue;
            form.add(e.getKey(), e.getValue());
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(form, headers);
        RestTemplate restTemplate = new RestTemplate();
        String resp;
        try {
            resp = restTemplate.postForObject(ALIPAY_SANDBOX_GATEWAY + "?charset=utf-8", entity, String.class);
        } catch (Exception e) {
            return null;
        }
        if (resp == null || resp.trim().isEmpty()) {
            return null;
        }
        try {
            JsonNode root = objectMapper.readTree(resp);
            JsonNode node = root.path("alipay_trade_query_response");
            String code = node.path("code").asText();
            if (!"10000".equals(code)) {
                return null;
            }
            Map<String, String> out = new LinkedHashMap<>();
            if (!node.path("trade_status").isMissingNode()) {
                out.put("trade_status", node.path("trade_status").asText());
            }
            if (!node.path("total_amount").isMissingNode()) {
                out.put("total_amount", node.path("total_amount").asText());
            }
            if (!node.path("trade_no").isMissingNode()) {
                out.put("trade_no", node.path("trade_no").asText());
            }
            return out;
        } catch (Exception e) {
            return null;
        }
    }

    private void ensureInitPayment(String orderNo, BigDecimal amount, String channel) {
        Payment existing = this.getOne(new LambdaQueryWrapper<Payment>().eq(Payment::getOrderNo, orderNo));
        if (existing == null) {
            Payment payment = new Payment();
            payment.setOrderNo(orderNo);
            payment.setChannel(channel);
            payment.setAmount(amount);
            payment.setStatus("INIT");
            this.save(payment);
            return;
        }
        if ("SUCCESS".equals(existing.getStatus())) {
            return;
        }
        boolean needUpdate = false;
        if (channel != null && (existing.getChannel() == null || !channel.equals(existing.getChannel()))) {
            existing.setChannel(channel);
            needUpdate = true;
        }
        if (amount != null && (existing.getAmount() == null || amount.compareTo(existing.getAmount()) != 0)) {
            existing.setAmount(amount);
            needUpdate = true;
        }
        if (existing.getStatus() == null || !"INIT".equals(existing.getStatus())) {
            existing.setStatus("INIT");
            needUpdate = true;
        }
        if (needUpdate) {
            this.updateById(existing);
        }
    }

    private String buildAlipayPagePayForm(String orderNo, BigDecimal totalAmount, String subject) {
        String amt = (totalAmount == null ? BigDecimal.ZERO : totalAmount).setScale(2, RoundingMode.HALF_UP).toPlainString();
        Map<String, String> biz = new LinkedHashMap<>();
        biz.put("out_trade_no", orderNo);
        biz.put("product_code", "FAST_INSTANT_TRADE_PAY");
        biz.put("total_amount", amt);
        biz.put("subject", subject);
        biz.put("timeout_express", "15m");
        if (!isBlank(alipaySandboxSellerId)) {
            biz.put("seller_id", alipaySandboxSellerId.trim());
        }
        String bizContent;
        try {
            bizContent = objectMapper.writeValueAsString(biz);
        } catch (Exception e) {
            throw new BusinessException(ResultCode.FAILED, "生成支付参数失败");
        }

        Map<String, String> params = new TreeMap<>();
        params.put("app_id", alipaySandboxAppId);
        params.put("method", "alipay.trade.page.pay");
        params.put("format", "JSON");
        params.put("charset", "utf-8");
        params.put("sign_type", "RSA2");
        params.put("timestamp", LocalDateTime.now().format(ALIPAY_TS_FMT));
        params.put("version", "1.0");
        if (!isBlank(alipaySandboxNotifyUrl)) {
            params.put("notify_url", alipaySandboxNotifyUrl);
        }
        if (!isBlank(alipaySandboxReturnUrl)) {
            params.put("return_url", alipaySandboxReturnUrl);
        }
        params.put("biz_content", bizContent);

        String signContent = buildSignContent(params);
        String sign;
        try {
            sign = rsa2Sign(signContent, alipaySandboxPrivateKey);
        } catch (Exception e) {
            throw new BusinessException(ResultCode.FAILED, "支付宝沙箱签名失败，请检查应用私钥格式");
        }
        params.put("sign", sign);

        StringBuilder html = new StringBuilder();
        html.append("<!doctype html><html><head><meta charset=\"utf-8\"/><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"/>")
                .append("<title>支付宝沙箱支付</title>")
                .append("<link rel=\"icon\" href=\"data:,\"/>")
                .append("</head><body style=\"font-family:Arial,sans-serif;max-width:720px;margin:40px auto;padding:0 16px;\">");
        html.append("<h3>正在跳转支付宝沙箱收银台...</h3>");
        html.append("<div style=\"color:#666;margin:8px 0 6px;\">提示：沙箱环境请使用沙箱版支付宝/沙箱买家账号支付；使用正式支付宝App可能出现 ACCOUNT_PAY_APPLY_FAIL。</div>");
        html.append("<div style=\"color:#666;margin:8px 0 16px;\">如未自动跳转，请点击下方按钮。</div>");
        html.append("<form id=\"alipaysubmit\" name=\"alipaysubmit\" action=\"").append(ALIPAY_SANDBOX_GATEWAY).append("?charset=utf-8\" method=\"POST\">");
        for (Map.Entry<String, String> e : params.entrySet()) {
            html.append("<input type=\"hidden\" name=\"")
                    .append(escapeHtml(e.getKey()))
                    .append("\" value=\"")
                    .append(escapeHtml(e.getValue()))
                    .append("\"/>");
        }
        html.append("<button type=\"submit\" style=\"padding:10px 14px;border:1px solid #1677ff;background:#1677ff;color:#fff;border-radius:6px;\">继续支付</button>");
        html.append("</form>");
        html.append("<script>setTimeout(function(){document.forms['alipaysubmit'].submit();}, 50);</script>");
        html.append("</body></html>");
        return html.toString();
    }

    private boolean verifyAlipaySign(Map<String, String> params, String signBase64) {
        String fixedSign = normalizeAlipaySign(signBase64);
        if (fixedSign == null || fixedSign.trim().isEmpty()) {
            return false;
        }
        Map<String, String> data = new TreeMap<>();
        for (Map.Entry<String, String> e : params.entrySet()) {
            String k = e.getKey();
            if (k == null) continue;
            if ("sign".equals(k) || "sign_type".equals(k)) continue;
            String v = e.getValue();
            if (v == null || v.trim().isEmpty()) continue;
            data.put(k, v);
        }
        String content = buildSignContent(data);
        try {
            return rsa2Verify(content, fixedSign, alipaySandboxPublicKey);
        } catch (Exception e) {
            return false;
        }
    }

    private String normalizeAlipaySign(String signBase64) {
        if (signBase64 == null) return null;
        String s = signBase64.trim();
        if (s.indexOf(' ') >= 0) {
            s = s.replace(" ", "+");
        }
        return s;
    }

    private String buildSignContent(Map<String, String> params) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : params.entrySet()) {
            String k = e.getKey();
            String v = e.getValue();
            if (k == null || v == null || v.trim().isEmpty()) continue;
            if (sb.length() > 0) sb.append("&");
            sb.append(k).append("=").append(v);
        }
        return sb.toString();
    }

    private String rsa2Sign(String content, String privateKeyStr) throws Exception {
        PrivateKey privateKey = loadPrivateKey(privateKeyStr);
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(privateKey);
        signature.update(content.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(signature.sign());
    }

    private boolean rsa2Verify(String content, String signBase64, String publicKeyStr) throws Exception {
        PublicKey publicKey = loadPublicKey(publicKeyStr);
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initVerify(publicKey);
        signature.update(content.getBytes(StandardCharsets.UTF_8));
        byte[] signBytes = Base64.getDecoder().decode(signBase64);
        return signature.verify(signBytes);
    }

    private PrivateKey loadPrivateKey(String key) throws Exception {
        String k = normalizeKey(key);
        byte[] bytes = Base64.getDecoder().decode(k);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        try {
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(bytes);
            return kf.generatePrivate(spec);
        } catch (Exception ignored) {
            RSAPrivateCrtKeySpec spec = parsePkcs1PrivateKey(bytes);
            return kf.generatePrivate(spec);
        }
    }

    private PublicKey loadPublicKey(String key) throws Exception {
        String k = normalizeKey(key);
        byte[] bytes = Base64.getDecoder().decode(k);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        try {
            X509EncodedKeySpec spec = new X509EncodedKeySpec(bytes);
            return kf.generatePublic(spec);
        } catch (Exception ignored) {
            RSAPublicKeySpec spec = parsePkcs1PublicKey(bytes);
            return kf.generatePublic(spec);
        }
    }

    private String normalizeKey(String key) {
        String k = key.trim();
        k = k.replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replace("-----BEGIN RSA PRIVATE KEY-----", "")
                .replace("-----END RSA PRIVATE KEY-----", "")
                .replace("-----BEGIN PUBLIC KEY-----", "").replace("-----END PUBLIC KEY-----", "")
                .replace("-----BEGIN RSA PUBLIC KEY-----", "")
                .replace("-----END RSA PUBLIC KEY-----", "")
                .replaceAll("\\s+", "");
        return k;
    }

    private RSAPrivateCrtKeySpec parsePkcs1PrivateKey(byte[] pkcs1) {
        DerReader reader = new DerReader(pkcs1);
        DerReader seq = reader.readSequence();
        seq.readInteger();
        BigInteger modulus = seq.readInteger();
        BigInteger publicExponent = seq.readInteger();
        BigInteger privateExponent = seq.readInteger();
        BigInteger prime1 = seq.readInteger();
        BigInteger prime2 = seq.readInteger();
        BigInteger exponent1 = seq.readInteger();
        BigInteger exponent2 = seq.readInteger();
        BigInteger coefficient = seq.readInteger();
        return new RSAPrivateCrtKeySpec(modulus, publicExponent, privateExponent, prime1, prime2, exponent1, exponent2, coefficient);
    }

    private RSAPublicKeySpec parsePkcs1PublicKey(byte[] pkcs1) {
        DerReader reader = new DerReader(pkcs1);
        DerReader seq = reader.readSequence();
        BigInteger modulus = seq.readInteger();
        BigInteger publicExponent = seq.readInteger();
        return new RSAPublicKeySpec(modulus, publicExponent);
    }

    private static class DerReader {
        private final byte[] data;
        private int pos;

        private DerReader(byte[] data) {
            this.data = data;
        }

        private DerReader readSequence() {
            int tag = readByte();
            if (tag != 0x30) {
                throw new IllegalArgumentException("not a sequence");
            }
            int len = readLength();
            byte[] bytes = readBytes(len);
            return new DerReader(bytes);
        }

        private BigInteger readInteger() {
            int tag = readByte();
            if (tag != 0x02) {
                throw new IllegalArgumentException("not an integer");
            }
            int len = readLength();
            byte[] bytes = readBytes(len);
            return new BigInteger(1, stripLeadingZeros(bytes));
        }

        private int readByte() {
            if (pos >= data.length) {
                throw new IllegalArgumentException("unexpected EOF");
            }
            return data[pos++] & 0xff;
        }

        private int readLength() {
            int b = readByte();
            if ((b & 0x80) == 0) {
                return b;
            }
            int numBytes = b & 0x7f;
            int len = 0;
            for (int i = 0; i < numBytes; i++) {
                len = (len << 8) | readByte();
            }
            return len;
        }

        private byte[] readBytes(int len) {
            if (len < 0 || pos + len > data.length) {
                throw new IllegalArgumentException("length out of range");
            }
            byte[] out = Arrays.copyOfRange(data, pos, pos + len);
            pos += len;
            return out;
        }

        private static byte[] stripLeadingZeros(byte[] b) {
            int i = 0;
            while (i < b.length - 1 && b[i] == 0x00) {
                i++;
            }
            return i == 0 ? b : Arrays.copyOfRange(b, i, b.length);
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private boolean isPlaceholder(String s) {
        if (s == null) return false;
        String t = s.trim();
        return t.startsWith("your_") || t.contains("your_app") || t.contains("your_private") || t.contains("your_alipay");
    }

    private String buildReservationNotPayableMessage(Reservation reservation) {
        String status = reservation == null ? null : reservation.getStatus();
        String orderNo = reservation == null ? null : reservation.getOrderNo();
        if (status == null || status.trim().isEmpty()) {
            return "订单当前状态不可支付";
        }
        String s = status.trim();
        String prefix = "订单当前状态不可支付";
        if ("PAID".equals(s)) {
            prefix = "订单已支付，无需重复支付";
        } else if ("cancelled".equals(s)) {
            prefix = "订单已取消，无法支付";
        } else if ("timeout".equals(s)) {
            prefix = "订单已超时，无法支付，请重新下单";
        } else if ("active".equals(s) || "completed".equals(s)) {
            prefix = "订单已开始或已完成，无法支付";
        }
        if (orderNo == null || orderNo.trim().isEmpty()) {
            return prefix + "（status=" + s + "）";
        }
        return prefix + "（订单号=" + orderNo + "，status=" + s + "）";
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    /**
     * 支付成功后将资金入账到平台账户
     * Requirements: 4.1, 4.2, 4.3, 4.4
     * 
     * @param reservation 预约订单
     * @param payAmount 支付金额
     */
    private void creditPlatformAccountForPayment(Reservation reservation, BigDecimal payAmount) {
        if (payAmount == null || payAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        Long lotId = reservation.getLotId();
        Long operatorId = null;

        // 获取停车场对应的运营商ID
        if (lotId != null) {
            ParkingLot parkingLot = parkingLotMapper.selectById(lotId);
            if (parkingLot != null) {
                operatorId = parkingLot.getOperatorId();
            }
        }

        String remark = String.format("用户支付停车预约订单 %s", reservation.getOrderNo());
        
        // 调用账户服务入账
        accountService.creditPlatformAccount(payAmount, reservation.getOrderNo(), lotId, operatorId, remark);
    }
}
