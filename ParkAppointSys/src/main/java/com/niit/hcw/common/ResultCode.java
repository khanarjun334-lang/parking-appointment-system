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
    RESERVATION_EXPIRED(3002, "预约已过期");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
