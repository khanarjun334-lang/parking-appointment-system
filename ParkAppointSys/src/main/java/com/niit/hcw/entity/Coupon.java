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
@TableName("coupons")
public class Coupon extends BaseEntity {
    private String name;
    private String type; // amount, percent
    private BigDecimal value;
    private BigDecimal minSpend;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
    
    private Integer totalCount;
    private Integer status;
    
    /**
     * 作用域：platform(平台级) 或 operator(运营商级)
     * 平台级优惠券由系统管理员发放，所有停车场均可使用
     * 运营商级优惠券由运营商发放，仅限该运营商旗下停车场使用
     * Requirements: 1.1, 1.2
     */
    private String scope;
    
    /**
     * 运营商ID（仅当 scope='operator' 时有效）
     * Requirements: 1.2
     */
    private Long operatorId;
    
    /**
     * 已领取数量，用于库存控制
     * Requirements: 2.2, 2.6
     */
    private Integer claimedCount;
}
