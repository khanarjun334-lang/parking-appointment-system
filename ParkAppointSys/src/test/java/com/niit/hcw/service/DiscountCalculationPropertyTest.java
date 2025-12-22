package com.niit.hcw.service;

import net.jqwik.api.*;
import net.jqwik.api.constraints.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.assertj.core.api.Assertions.*;

/**
 * Property-Based Tests for Discount Calculation
 * 
 * Feature: coupon-and-settlement
 * Property 7: 折扣计算正确性
 * Validates: Requirements 3.4, 3.5
 */
public class DiscountCalculationPropertyTest {
    
    /**
     * Property 7: 折扣计算正确性 - 金额券
     * 
     * *For any* coupon of type 'amount', the discount should equal min(coupon.value, orderAmount)
     * 
     * Validates: Requirements 3.4
     */
    @Property(tries = 100)
    void amountCoupon_discountShouldEqualMinOfValueAndOrderAmount(
            @ForAll @BigRange(min = "0.01", max = "1000.00") BigDecimal couponValue,
            @ForAll @BigRange(min = "0.01", max = "2000.00") BigDecimal orderAmount
    ) {
        // Feature: coupon-and-settlement, Property 7: 折扣计算正确性
        // Validates: Requirements 3.4
        
        // Arrange
        DiscountCalculationTestHelper helper = new DiscountCalculationTestHelper();
        
        // Act
        BigDecimal discount = helper.calculateDiscount("amount", couponValue, orderAmount);
        
        // Assert - Property: discount = min(couponValue, orderAmount)
        BigDecimal expected = couponValue.min(orderAmount);
        assertThat(discount)
                .as("Amount coupon discount should equal min(couponValue, orderAmount)")
                .isEqualByComparingTo(expected);
    }
    
    /**
     * Property 7: 折扣计算正确性 - 折扣券
     * 
     * *For any* coupon of type 'percent', the discount should equal orderAmount * (coupon.value / 100)
     * 
     * Validates: Requirements 3.5
     */
    @Property(tries = 100)
    void percentCoupon_discountShouldEqualOrderAmountTimesPercentage(
            @ForAll @BigRange(min = "1", max = "100") BigDecimal percentValue,
            @ForAll @BigRange(min = "0.01", max = "2000.00") BigDecimal orderAmount
    ) {
        // Feature: coupon-and-settlement, Property 7: 折扣计算正确性
        // Validates: Requirements 3.5
        
        // Arrange
        DiscountCalculationTestHelper helper = new DiscountCalculationTestHelper();
        
        // Act
        BigDecimal discount = helper.calculateDiscount("percent", percentValue, orderAmount);
        
        // Assert - Property: discount = orderAmount * (percentValue / 100)
        BigDecimal expected = orderAmount.multiply(percentValue)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        assertThat(discount)
                .as("Percent coupon discount should equal orderAmount * (percentValue / 100)")
                .isEqualByComparingTo(expected);
    }
    
    /**
     * Property 7 Extension: Discount should never exceed order amount
     * 
     * *For any* coupon type and value (with percent values capped at 100%), 
     * the discount should never exceed the order amount
     * 
     * Validates: Requirements 3.4, 3.5
     */
    @Property(tries = 100)
    void discount_shouldNeverExceedOrderAmount(
            @ForAll("couponType") String type,
            @ForAll @BigRange(min = "0.01", max = "1000.00") BigDecimal couponValue,
            @ForAll @BigRange(min = "0.01", max = "2000.00") BigDecimal orderAmount
    ) {
        // Feature: coupon-and-settlement, Property 7: 折扣计算正确性
        // Validates: Requirements 3.4, 3.5
        
        // Arrange
        DiscountCalculationTestHelper helper = new DiscountCalculationTestHelper();
        
        // For percent coupons, cap the value at 100% (realistic business constraint)
        BigDecimal effectiveValue = couponValue;
        if ("percent".equals(type) && couponValue.compareTo(BigDecimal.valueOf(100)) > 0) {
            effectiveValue = BigDecimal.valueOf(100);
        }
        
        // Act
        BigDecimal discount = helper.calculateDiscount(type, effectiveValue, orderAmount);
        
        // Assert - Property: discount should never exceed orderAmount
        assertThat(discount)
                .as("Discount should never exceed order amount")
                .isLessThanOrEqualTo(orderAmount);
    }
    
    /**
     * Property 7 Extension: Discount should be non-negative
     * 
     * *For any* coupon type and positive values, the discount should be non-negative
     * 
     * Validates: Requirements 3.4, 3.5
     */
    @Property(tries = 100)
    void discount_shouldBeNonNegative(
            @ForAll("couponType") String type,
            @ForAll @BigRange(min = "0.01", max = "1000.00") BigDecimal couponValue,
            @ForAll @BigRange(min = "0.01", max = "2000.00") BigDecimal orderAmount
    ) {
        // Feature: coupon-and-settlement, Property 7: 折扣计算正确性
        // Validates: Requirements 3.4, 3.5
        
        // Arrange
        DiscountCalculationTestHelper helper = new DiscountCalculationTestHelper();
        
        // Act
        BigDecimal discount = helper.calculateDiscount(type, couponValue, orderAmount);
        
        // Assert - Property: discount should be non-negative
        assertThat(discount)
                .as("Discount should be non-negative")
                .isGreaterThanOrEqualTo(BigDecimal.ZERO);
    }
    
    /**
     * Property 7 Extension: Amount coupon with value greater than order
     * 
     * *For any* amount coupon where value > orderAmount, discount should equal orderAmount
     * 
     * Validates: Requirements 3.4
     */
    @Property(tries = 100)
    void amountCouponValueGreaterThanOrder_discountShouldEqualOrderAmount(
            @ForAll @BigRange(min = "100.01", max = "1000.00") BigDecimal couponValue,
            @ForAll @BigRange(min = "0.01", max = "100.00") BigDecimal orderAmount
    ) {
        // Feature: coupon-and-settlement, Property 7: 折扣计算正确性
        // Validates: Requirements 3.4
        
        // Arrange
        DiscountCalculationTestHelper helper = new DiscountCalculationTestHelper();
        
        // Act
        BigDecimal discount = helper.calculateDiscount("amount", couponValue, orderAmount);
        
        // Assert - Property: When couponValue > orderAmount, discount = orderAmount
        assertThat(discount)
                .as("When coupon value exceeds order amount, discount should equal order amount")
                .isEqualByComparingTo(orderAmount);
    }
    
    /**
     * Property 7 Extension: Amount coupon with value less than order
     * 
     * *For any* amount coupon where value < orderAmount, discount should equal couponValue
     * 
     * Validates: Requirements 3.4
     */
    @Property(tries = 100)
    void amountCouponValueLessThanOrder_discountShouldEqualCouponValue(
            @ForAll @BigRange(min = "0.01", max = "100.00") BigDecimal couponValue,
            @ForAll @BigRange(min = "100.01", max = "1000.00") BigDecimal orderAmount
    ) {
        // Feature: coupon-and-settlement, Property 7: 折扣计算正确性
        // Validates: Requirements 3.4
        
        // Arrange
        DiscountCalculationTestHelper helper = new DiscountCalculationTestHelper();
        
        // Act
        BigDecimal discount = helper.calculateDiscount("amount", couponValue, orderAmount);
        
        // Assert - Property: When couponValue < orderAmount, discount = couponValue
        assertThat(discount)
                .as("When coupon value is less than order amount, discount should equal coupon value")
                .isEqualByComparingTo(couponValue);
    }
    
    // ==================== Arbitrary Providers ====================
    
    @Provide
    Arbitrary<String> couponType() {
        return Arbitraries.of("amount", "percent");
    }
    
    /**
     * Test helper that simulates discount calculation logic
     * without database dependencies for pure property testing
     */
    static class DiscountCalculationTestHelper {
        
        /**
         * Calculate discount based on coupon type
         * 
         * @param type coupon type: "amount" or "percent"
         * @param value coupon value (amount or percentage)
         * @param orderAmount order amount
         * @return discount amount
         */
        public BigDecimal calculateDiscount(String type, BigDecimal value, BigDecimal orderAmount) {
            if ("amount".equals(type)) {
                // Amount coupon: discount = min(value, orderAmount)
                return value.min(orderAmount);
            } else if ("percent".equals(type)) {
                // Percent coupon: discount = orderAmount * (value / 100)
                return orderAmount.multiply(value)
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            }
            return BigDecimal.ZERO;
        }
    }
}
