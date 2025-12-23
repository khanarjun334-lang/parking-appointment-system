package com.niit.hcw.common;

import lombok.Getter;

@Getter
public enum ResultCode {
    SUCCESS(200, "操作成功"),
    FAILED(500, "操作失败"),
    VALIDATE_FAILED(400, "参数检验失败"),
    UNAUTHORIZED(401, "暂无登录或token已经过期"),
    FORBIDDEN(403, "没有相关权限"),
    
    // 业务错误码 1000~1999
    USER_NOT_EXIST(1001, "用户不存在"),
    USER_PASSWORD_ERROR(1002, "用户名或密码错误"),
    USER_EXIST(1003, "用户已存在"),
    
    // 停车场错误码 2000~2999
    PARKING_LOT_NOT_EXIST(2001, "停车场不存在"),
    PARKING_SPACE_FULL(2002, "车位已满"),
    
    // 预约错误码 3000~3999
    RESERVATION_CONFLICT(3001, "预约时间冲突"),
    RESERVATION_EXPIRED(3002, "预约已过期"),
    
    // 优惠券错误码 4000~4999
    COUPON_NOT_FOUND(4001, "优惠券不存在"),
    COUPON_NOT_STARTED(4002, "优惠券未开始"),
    COUPON_EXPIRED(4003, "优惠券已过期"),
    COUPON_ALREADY_CLAIMED(4004, "已领取过该优惠券"),
    COUPON_QUOTA_EXHAUSTED(4005, "优惠券已领完"),
    COUPON_NOT_APPLICABLE(4006, "优惠券不适用于该停车场"),
    COUPON_MIN_SPEND_NOT_MET(4007, "不满足最低消费"),
    COUPON_ALREADY_USED(4008, "优惠券已使用"),
    COUPON_PERMISSION_DENIED(4009, "无权创建该优惠券"),
    
    // 分账错误码 5000~5999
    SETTLEMENT_NOT_FOUND(5001, "分账记录不存在"),
    SETTLEMENT_ALREADY_COMPLETED(5002, "分账已完成"),
    OPERATOR_ACCOUNT_NOT_FOUND(5003, "运营商账户不存在"),
    INSUFFICIENT_PLATFORM_BALANCE(5004, "平台账户余额不足"),
    
    // 核销错误码 6000~6999
    ORDER_NOT_FOUND(6001, "订单不存在"),
    INVALID_STATUS_FOR_ENTRY(6002, "订单状态不允许入场核销"),
    INVALID_STATUS_FOR_EXIT(6003, "订单状态不允许出场核销"),
    INSUFFICIENT_BALANCE(6004, "余额不足"),
    VERIFICATION_UNAUTHORIZED(6005, "无权限执行核销"),
    RECHARGE_FAILED(6006, "充值失败");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
