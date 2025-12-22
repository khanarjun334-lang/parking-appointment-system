package com.niit.hcw.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 费用预估返回VO
 */
@Data
public class FeeEstimateVO {
    
    /**
     * 收费规则名称
     */
    private String ruleName;
    
    /**
     * 收费规则描述（如：首2小时5元，之后每小时3元，每日封顶30元）
     */
    private String ruleDescription;
    
    /**
     * 停车时长（分钟）
     */
    private Long durationMinutes;
    
    /**
     * 停车时长描述（如：8小时20分钟）
     */
    private String durationText;
    
    /**
     * 原价（未优惠前的费用）
     */
    private BigDecimal originalFee;
    
    /**
     * 优惠券折扣金额
     */
    private BigDecimal couponDiscount;
    
    /**
     * 优惠券名称
     */
    private String couponName;
    
    /**
     * 实付金额
     */
    private BigDecimal finalFee;
    
    /**
     * 基础费用（首X分钟）
     */
    private BigDecimal baseFee;
    
    /**
     * 基础时长（分钟）
     */
    private Integer baseMinutes;
    
    /**
     * 超时费用（应用倍率后）
     */
    private BigDecimal extraFee;
    
    /**
     * 超时费用原价（未应用倍率）
     */
    private BigDecimal extraFeeOriginal;
    
    /**
     * 当前适用的价格倍率
     */
    private BigDecimal priceMultiplier;
    
    /**
     * 倍率类型描述（如：工作日优惠、周末加价）
     */
    private String multiplierDesc;
    
    /**
     * 是否触发每日封顶
     */
    private Boolean cappedByDaily;
    
    /**
     * 每日封顶金额
     */
    private BigDecimal dailyCap;
    
    /**
     * 计费单位时长（分钟）
     */
    private Integer unitMinutes;
    
    /**
     * 计费单位价格
     */
    private BigDecimal unitPrice;
    
    /**
     * 计费单位数量
     */
    private Integer unitCount;
}
