package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.niit.hcw.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("operator_parking_lots")
public class OperatorParkingLot extends BaseEntity {
    private Long operatorId;
    private Long lotId;
}
