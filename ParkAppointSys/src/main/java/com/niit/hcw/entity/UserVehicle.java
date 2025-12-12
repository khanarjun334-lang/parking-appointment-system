package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.niit.hcw.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_vehicles")
public class UserVehicle extends BaseEntity {
    private Long userId;
    private String plateNo;
    private String brand;
    private String color;
    private Integer isEv;
    private Integer isDefault;
}
