package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.niit.hcw.common.FullEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("parking_spaces")
public class ParkingSpace extends FullEntity {
    private Long lotId;
    private String code;
    private String zone;
    private String floor;
    private String status; // available, reserved, occupied, offline
    private String type; // normal, disabled, ev, vip
    private Integer hasCharger;
}
