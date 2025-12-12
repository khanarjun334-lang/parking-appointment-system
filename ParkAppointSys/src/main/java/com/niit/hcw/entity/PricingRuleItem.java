package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.niit.hcw.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pricing_rule_items")
public class PricingRuleItem extends BaseEntity {
    private Long ruleId;
    private String dayType; // all, workday, weekend, holiday
    private LocalTime startHour;
    private LocalTime endHour;
    private BigDecimal priceMultiplier;
}
