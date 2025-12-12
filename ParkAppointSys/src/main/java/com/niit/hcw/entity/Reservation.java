package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.niit.hcw.common.FullEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("reservations")
public class Reservation extends FullEntity {
    private String orderNo;
    private Long userId;
    private Long lotId;
    private Long spaceId;
    private String vehiclePlate;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status; // PENDING, PAID, active, completed, cancelled, timeout
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal payAmount;
    private String payChannel;
    private LocalDateTime payTime;
    private String cancelReason;

    @Version
    private Integer version;
}
