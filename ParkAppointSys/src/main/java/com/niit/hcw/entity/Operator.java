package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.niit.hcw.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("operators")
public class Operator extends BaseEntity {
    private String name;
    private String contactName;
    private String mobile;
    private String email;
    private Integer status;
}
