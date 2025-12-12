package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.niit.hcw.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("lot_gates")
public class LotGate extends BaseEntity {
    private Long lotId;
    private String code;
    private String name;
    private String type; // entry, exit
    private String deviceId;
    private Integer status;
}
