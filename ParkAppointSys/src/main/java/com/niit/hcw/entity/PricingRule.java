package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.niit.hcw.common.FullEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pricing_rules")
public class PricingRule extends FullEntity {
    private Long lotId;
    private String name;
    private Integer priority;
    private String ruleType; // hourly, tiered, flat
    private BigDecimal basePrice;
    private Integer baseMinutes;
    private BigDecimal unitPrice;
    private Integer unitMinutes;
    private BigDecimal dailyCap;
    private Integer isDefault;
}
