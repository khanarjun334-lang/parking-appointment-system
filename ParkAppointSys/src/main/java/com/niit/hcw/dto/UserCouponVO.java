package com.niit.hcw.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户优惠券视图对象
 * Requirements: 3.1 - 用户使用优惠券
 */
@Data
public class UserCouponVO {
    
    /**
     * user_coupon.id
     */
    private Long id;
    
    /**
     * 优惠券模板ID
     */
    private Long couponId;
    
    /**
     * 优惠券名称
     */
    private String name;
    
    /**
     * 优惠券类型：amount(金额券) / percent(折扣券)
     */
    private String type;
    
    /**
     * 面值/折扣率
     */
    private BigDecimal value;
    
    /**
     * 最低消费
     */
    private BigDecimal minSpend;
    
    /**
     * 有效期开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    
    /**
     * 有效期结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
    
    /**
     * 状态：unused(未使用) / used(已使用) / expired(已过期)
     */
    private String status;
    
    /**
     * 作用域：platform(平台级) / operator(运营商级)
     */
    private String scope;
    
    /**
     * 运营商ID（operator级别）
     */
    private Long operatorId;
    
    /**
     * 运营商名称
     */
    private String operatorName;
    
    /**
     * 是否可用于当前订单
     */
    private Boolean applicable;
    
    /**
     * 不可用原因
     */
    private String notApplicableReason;
}
