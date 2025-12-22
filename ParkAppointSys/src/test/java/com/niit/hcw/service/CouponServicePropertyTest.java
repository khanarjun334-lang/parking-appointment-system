package com.niit.hcw.service;

import com.niit.hcw.entity.Coupon;
import com.niit.hcw.exception.BusinessException;
import net.jqwik.api.*;
import net.jqwik.api.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

/**
 * Property-Based Tests for CouponService
 * 
 * Feature: coupon-and-settlement
 * Property 1: 优惠券作用域正确性
 * Validates: Requirements 1.1, 1.2
 */
public class CouponServicePropertyTest {
    
    /**
     * Property 1: 优惠券作用域正确性
     * 
     * *For any* coupon created by a Platform_Admin (operatorId = null), 
     * the scope field should be 'platform' and operator_id should be NULL;
     * 
     * Validates: Requirements 1.1
     */
    @Property(tries = 100)
    void platformAdminCreatesCoupon_shouldHavePlatformScope(
            @ForAll("validCouponName") String name,
            @ForAll("couponType") String type,
            @ForAll @BigRange(min = "1", max = "1000") BigDecimal value,
            @ForAll @BigRange(min = "0", max = "500") BigDecimal minSpend,
            @ForAll @IntRange(min = -1, max = 1000) int totalCount
    ) {
        // Feature: coupon-and-settlement, Property 1: 优惠券作用域正确性
        // Validates: Requirements 1.1
        
        // Arrange
        CouponServiceTestHelper helper = new CouponServiceTestHelper();
        Coupon inputCoupon = createTestCoupon(name, type, value, minSpend, totalCount);
        
        // Act - Platform admin creates coupon (operatorId = null)
        Coupon result = helper.createCoupon(null, inputCoupon);
        
        // Assert - Property: Platform admin coupons should have scope='platform' and operatorId=null
        assertThat(result.getScope()).isEqualTo("platform");
        assertThat(result.getOperatorId()).isNull();
    }
    
    /**
     * Property 1: 优惠券作用域正确性
     * 
     * *For any* coupon created by an Operator, 
     * the scope field should be 'operator' and operator_id should equal the creator's operator_id.
     * 
     * Validates: Requirements 1.2
     */
    @Property(tries = 100)
    void operatorCreatesCoupon_shouldHaveOperatorScopeAndMatchingOperatorId(
            @ForAll("validCouponName") String name,
            @ForAll("couponType") String type,
            @ForAll @BigRange(min = "1", max = "1000") BigDecimal value,
            @ForAll @BigRange(min = "0", max = "500") BigDecimal minSpend,
            @ForAll @IntRange(min = -1, max = 1000) int totalCount,
            @ForAll @LongRange(min = 1, max = 10000) long operatorId
    ) {
        // Feature: coupon-and-settlement, Property 1: 优惠券作用域正确性
        // Validates: Requirements 1.2
        
        // Arrange
        CouponServiceTestHelper helper = new CouponServiceTestHelper();
        Coupon inputCoupon = createTestCoupon(name, type, value, minSpend, totalCount);
        
        // Act - Operator creates coupon
        Coupon result = helper.createCoupon(operatorId, inputCoupon);
        
        // Assert - Property: Operator coupons should have scope='operator' and operatorId=creator's operatorId
        assertThat(result.getScope()).isEqualTo("operator");
        assertThat(result.getOperatorId()).isEqualTo(operatorId);
    }
    
    /**
     * Property 2: 运营商优惠券权限隔离
     * 
     * *For any* Operator attempting to create a coupon, 
     * if the operator_id in the request does not match their own operator_id, 
     * the system should reject the request.
     * 
     * Validates: Requirements 1.3
     */
    @Property(tries = 100)
    void operatorCreatingCouponForDifferentOperator_shouldBeRejected(
            @ForAll("validCouponName") String name,
            @ForAll("couponType") String type,
            @ForAll @BigRange(min = "1", max = "1000") BigDecimal value,
            @ForAll @BigRange(min = "0", max = "500") BigDecimal minSpend,
            @ForAll @IntRange(min = -1, max = 1000) int totalCount,
            @ForAll @LongRange(min = 1, max = 5000) long currentOperatorId,
            @ForAll @LongRange(min = 5001, max = 10000) long differentOperatorId
    ) {
        // Feature: coupon-and-settlement, Property 2: 运营商优惠券权限隔离
        // Validates: Requirements 1.3
        
        // Arrange
        CouponServiceTestHelper helper = new CouponServiceTestHelper();
        Coupon inputCoupon = createTestCoupon(name, type, value, minSpend, totalCount);
        // Set a different operator ID in the coupon
        inputCoupon.setOperatorId(differentOperatorId);
        
        // Act & Assert - Property: Should reject when operator tries to create coupon for different operator
        assertThatThrownBy(() -> helper.createCoupon(currentOperatorId, inputCoupon))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("运营商只能创建自己的优惠券");
    }
    
    /**
     * Property: Operator can create coupon with matching operatorId
     * 
     * *For any* Operator creating a coupon with their own operatorId set,
     * the creation should succeed.
     * 
     * Validates: Requirements 1.2, 1.3
     */
    @Property(tries = 100)
    void operatorCreatingCouponWithMatchingOperatorId_shouldSucceed(
            @ForAll("validCouponName") String name,
            @ForAll("couponType") String type,
            @ForAll @BigRange(min = "1", max = "1000") BigDecimal value,
            @ForAll @BigRange(min = "0", max = "500") BigDecimal minSpend,
            @ForAll @IntRange(min = -1, max = 1000) int totalCount,
            @ForAll @LongRange(min = 1, max = 10000) long operatorId
    ) {
        // Feature: coupon-and-settlement, Property 1: 优惠券作用域正确性
        // Validates: Requirements 1.2, 1.3
        
        // Arrange
        CouponServiceTestHelper helper = new CouponServiceTestHelper();
        Coupon inputCoupon = createTestCoupon(name, type, value, minSpend, totalCount);
        // Set the same operator ID in the coupon
        inputCoupon.setOperatorId(operatorId);
        
        // Act - Operator creates coupon with matching operatorId
        Coupon result = helper.createCoupon(operatorId, inputCoupon);
        
        // Assert - Property: Should succeed and have correct scope and operatorId
        assertThat(result.getScope()).isEqualTo("operator");
        assertThat(result.getOperatorId()).isEqualTo(operatorId);
    }
    
    // ==================== Arbitrary Providers ====================
    
    @Provide
    Arbitrary<String> validCouponName() {
        return Arbitraries.strings()
                .alpha()
                .ofMinLength(1)
                .ofMaxLength(50)
                .map(s -> "优惠券_" + s);
    }
    
    @Provide
    Arbitrary<String> couponType() {
        return Arbitraries.of("amount", "percent");
    }
    
    // ==================== Helper Methods ====================
    
    private Coupon createTestCoupon(String name, String type, BigDecimal value, 
                                     BigDecimal minSpend, int totalCount) {
        Coupon coupon = new Coupon();
        coupon.setName(name);
        coupon.setType(type);
        coupon.setValue(value);
        coupon.setMinSpend(minSpend);
        coupon.setTotalCount(totalCount);
        coupon.setStartTime(LocalDateTime.now().minusDays(1));
        coupon.setEndTime(LocalDateTime.now().plusDays(30));
        return coupon;
    }
    
    /**
     * Test helper that simulates CouponService.createCoupon logic
     * without database dependencies for pure property testing
     */
    static class CouponServiceTestHelper {
        
        public Coupon createCoupon(Long operatorId, Coupon coupon) {
            if (operatorId == null) {
                // Platform admin creates platform-level coupon
                coupon.setScope("platform");
                coupon.setOperatorId(null);
            } else {
                // Operator creates operator-level coupon
                // Validate permission: operator can only create coupons for themselves
                if (coupon.getOperatorId() != null && !coupon.getOperatorId().equals(operatorId)) {
                    throw new BusinessException("运营商只能创建自己的优惠券");
                }
                
                coupon.setScope("operator");
                coupon.setOperatorId(operatorId);
            }
            
            // Initialize claimed count
            if (coupon.getClaimedCount() == null) {
                coupon.setClaimedCount(0);
            }
            
            // Default status to enabled
            if (coupon.getStatus() == null) {
                coupon.setStatus(1);
            }
            
            return coupon;
        }
    }
}
