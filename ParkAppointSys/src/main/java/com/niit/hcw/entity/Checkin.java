package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.niit.hcw.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("checkins")
public class Checkin extends BaseEntity {
    private Long reservationId;
    private Long lotId;
    private String vehiclePlate;
    private Long entryGateId;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime entryTime;
    
    private String entryImage;
    private Long exitGateId;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime exitTime;
    
    private String exitImage;
    private BigDecimal parkingFee;
    private String status; // parking, left
}
