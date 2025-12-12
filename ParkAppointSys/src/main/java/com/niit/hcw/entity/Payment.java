package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.niit.hcw.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("payments")
public class Payment extends BaseEntity {
    private String orderNo;
    private String transId;
    private String channel;
    private BigDecimal amount;
    private String status; // INIT, SUCCESS, FAILED, REFUNDED
    private LocalDateTime paidAt;
    private String callbackJson;
}
