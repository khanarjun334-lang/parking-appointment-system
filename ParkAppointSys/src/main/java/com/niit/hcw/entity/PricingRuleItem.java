package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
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
    
    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime startHour;
    
    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime endHour;
    
    private BigDecimal priceMultiplier;
}
