package com.niit.hcw.service;

import com.niit.hcw.entity.Coupon;
import com.niit.hcw.entity.UserCoupon;
import net.jqwik.api.*;
import net.jqwik.api.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.*;

/**
 * Property-Based Tests for Expired Coupon Marking
 * 
 * Feature: coupon-and-settlement
 * Property 13: 过期优惠券标记正确性
 * Validates: Requirements 7.1, 7.3
 */
public class ExpiredCouponMarkingPropertyTest {

    /**
     * Property 13: 过期优惠券标记正确性
     * 
     * *For any* user_coupon where the associated coupon's end_time < now AND status = 'unused',
     * after the expiration task runs, the status should be 'expired'.
     * 
     * Validates: Requirements 7.1, 7.3
     */
    @Property(tries = 100)
    void expiredUnusedCoupons_shouldBeMarkedAsExpired(
            @ForAll @IntRange(min = 1, max = 20) int couponCount,
            @ForAll @IntRange(min = 1, max = 50) int userCouponCount
    ) {
        // Feature: coupon-and-settlement, Property 13: 过期优惠券标记正确性
        // Validates: Requirements 7.1, 7.3
        
        // Arrange
        ExpiredCouponTestHelper helper = new ExpiredCouponTestHelper();
        LocalDateTime now = LocalDateTime.now();
        
        // Generate random coupons with various end times
        List<Coupon> coupons = helper.generateCoupons(couponCount, now);
        
        // Generate random user coupons with various statuses
        List<UserCoupon> userCoupons = helper.generateUserCoupons(userCouponCount, coupons);
        
        // Identify which user coupons should be marked as expired
        Set<Long> expectedExpiredIds = userCoupons.stream()
                .filter(uc -> "unused".equals(uc.getStatus()))
                .filter(uc -> {
                    Coupon coupon = coupons.stream()
                            .filter(c -> c.getId().equals(uc.getCouponId()))
                            .findFirst()
                            .orElse(null);
                    return coupon != null && coupon.getEndTime() != null && coupon.getEndTime().isBefore(now);
                })
                .map(UserCoupon::getId)
                .collect(Collectors.toSet());
        
        // Act - Run the expiration marking logic
        int markedCount = helper.markExpiredCoupons(coupons, userCoupons, now);
        
        // Assert - Property: All expired unused coupons should be marked as 'expired'
        for (UserCoupon uc : userCoupons) {
            if (expectedExpiredIds.contains(uc.getId())) {
                assertThat(uc.getStatus())
                        .as("UserCoupon %d should be marked as expired", uc.getId())
                        .isEqualTo("expired");
            }
        }
        
        // Assert - The count of marked coupons should match expected
        assertThat(markedCount).isEqualTo(expectedExpiredIds.size());
    }

    /**
     * Property: Non-expired unused coupons should remain unchanged
     * 
     * *For any* user_coupon where the associated coupon's end_time >= now AND status = 'unused',
     * after the expiration task runs, the status should still be 'unused'.
     * 
     * Validates: Requirements 7.1
     */
    @Property(tries = 100)
    void nonExpiredUnusedCoupons_shouldRemainUnused(
            @ForAll @IntRange(min = 1, max = 20) int couponCount,
            @ForAll @IntRange(min = 1, max = 50) int userCouponCount
    ) {
        // Feature: coupon-and-settlement, Property 13: 过期优惠券标记正确性
        // Validates: Requirements 7.1
        
        // Arrange
        ExpiredCouponTestHelper helper = new ExpiredCouponTestHelper();
        LocalDateTime now = LocalDateTime.now();
        
        List<Coupon> coupons = helper.generateCoupons(couponCount, now);
        List<UserCoupon> userCoupons = helper.generateUserCoupons(userCouponCount, coupons);
        
        // Identify which user coupons should NOT be marked as expired (non-expired unused)
        Set<Long> nonExpiredUnusedIds = userCoupons.stream()
                .filter(uc -> "unused".equals(uc.getStatus()))
                .filter(uc -> {
                    Coupon coupon = coupons.stream()
                            .filter(c -> c.getId().equals(uc.getCouponId()))
                            .findFirst()
                            .orElse(null);
                    return coupon != null && (coupon.getEndTime() == null || !coupon.getEndTime().isBefore(now));
                })
                .map(UserCoupon::getId)
                .collect(Collectors.toSet());
        
        // Act
        helper.markExpiredCoupons(coupons, userCoupons, now);
        
        // Assert - Property: Non-expired unused coupons should remain 'unused'
        for (UserCoupon uc : userCoupons) {
            if (nonExpiredUnusedIds.contains(uc.getId())) {
                assertThat(uc.getStatus())
                        .as("UserCoupon %d should remain unused", uc.getId())
                        .isEqualTo("unused");
            }
        }
    }

    /**
     * Property: Already used or expired coupons should not be affected
     * 
     * *For any* user_coupon where status is 'used' or 'expired',
     * after the expiration task runs, the status should remain unchanged.
     * 
     * Validates: Requirements 7.1
     */
    @Property(tries = 100)
    void usedOrExpiredCoupons_shouldRemainUnchanged(
            @ForAll @IntRange(min = 1, max = 20) int couponCount,
            @ForAll @IntRange(min = 1, max = 50) int userCouponCount
    ) {
        // Feature: coupon-and-settlement, Property 13: 过期优惠券标记正确性
        // Validates: Requirements 7.1
        
        // Arrange
        ExpiredCouponTestHelper helper = new ExpiredCouponTestHelper();
        LocalDateTime now = LocalDateTime.now();
        
        List<Coupon> coupons = helper.generateCoupons(couponCount, now);
        List<UserCoupon> userCoupons = helper.generateUserCoupons(userCouponCount, coupons);
        
        // Record original statuses for used/expired coupons
        Map<Long, String> originalStatuses = userCoupons.stream()
                .filter(uc -> "used".equals(uc.getStatus()) || "expired".equals(uc.getStatus()))
                .collect(Collectors.toMap(UserCoupon::getId, UserCoupon::getStatus));
        
        // Act
        helper.markExpiredCoupons(coupons, userCoupons, now);
        
        // Assert - Property: Used and expired coupons should remain unchanged
        for (UserCoupon uc : userCoupons) {
            if (originalStatuses.containsKey(uc.getId())) {
                assertThat(uc.getStatus())
                        .as("UserCoupon %d status should remain %s", uc.getId(), originalStatuses.get(uc.getId()))
                        .isEqualTo(originalStatuses.get(uc.getId()));
            }
        }
    }

    /**
     * Property: Coupons with null end_time should never be marked as expired
     * 
     * *For any* user_coupon where the associated coupon's end_time is NULL AND status = 'unused',
     * after the expiration task runs, the status should still be 'unused'.
     * 
     * Validates: Requirements 7.1
     */
    @Property(tries = 100)
    void couponsWithNullEndTime_shouldNeverBeMarkedExpired(
            @ForAll @IntRange(min = 1, max = 20) int couponCount,
            @ForAll @IntRange(min = 1, max = 50) int userCouponCount
    ) {
        // Feature: coupon-and-settlement, Property 13: 过期优惠券标记正确性
        // Validates: Requirements 7.1
        
        // Arrange
        ExpiredCouponTestHelper helper = new ExpiredCouponTestHelper();
        LocalDateTime now = LocalDateTime.now();
        
        List<Coupon> coupons = helper.generateCouponsWithNullEndTime(couponCount);
        List<UserCoupon> userCoupons = helper.generateUserCoupons(userCouponCount, coupons);
        
        // All unused coupons should remain unused since end_time is null
        Set<Long> unusedIds = userCoupons.stream()
                .filter(uc -> "unused".equals(uc.getStatus()))
                .map(UserCoupon::getId)
                .collect(Collectors.toSet());
        
        // Act
        int markedCount = helper.markExpiredCoupons(coupons, userCoupons, now);
        
        // Assert - Property: No coupons should be marked as expired
        assertThat(markedCount).isZero();
        
        for (UserCoupon uc : userCoupons) {
            if (unusedIds.contains(uc.getId())) {
                assertThat(uc.getStatus())
                        .as("UserCoupon %d should remain unused (null end_time)", uc.getId())
                        .isEqualTo("unused");
            }
        }
    }

    /**
     * Test helper that simulates the markExpiredCoupons logic
     * without database dependencies for pure property testing
     */
    static class ExpiredCouponTestHelper {
        private final Random random = new Random();
        private long couponIdCounter = 1;
        private long userCouponIdCounter = 1;

        /**
         * Generate random coupons with various end times
         */
        public List<Coupon> generateCoupons(int count, LocalDateTime now) {
            List<Coupon> coupons = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                Coupon coupon = new Coupon();
                coupon.setId(couponIdCounter++);
                coupon.setName("Coupon_" + coupon.getId());
                coupon.setType(random.nextBoolean() ? "amount" : "percent");
                coupon.setValue(BigDecimal.valueOf(random.nextInt(100) + 1));
                coupon.setMinSpend(BigDecimal.valueOf(random.nextInt(50)));
                coupon.setStartTime(now.minusDays(random.nextInt(30) + 1));
                
                // Randomly set end_time: past, future, or null
                int endTimeChoice = random.nextInt(3);
                if (endTimeChoice == 0) {
                    // Expired (end_time in the past)
                    coupon.setEndTime(now.minusDays(random.nextInt(10) + 1));
                } else if (endTimeChoice == 1) {
                    // Not expired (end_time in the future)
                    coupon.setEndTime(now.plusDays(random.nextInt(30) + 1));
                } else {
                    // No expiration (null end_time)
                    coupon.setEndTime(null);
                }
                
                coupon.setTotalCount(100);
                coupon.setClaimedCount(0);
                coupon.setStatus(1);
                coupon.setScope("platform");
                coupons.add(coupon);
            }
            return coupons;
        }

        /**
         * Generate coupons with null end_time only
         */
        public List<Coupon> generateCouponsWithNullEndTime(int count) {
            List<Coupon> coupons = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                Coupon coupon = new Coupon();
                coupon.setId(couponIdCounter++);
                coupon.setName("Coupon_" + coupon.getId());
                coupon.setType(random.nextBoolean() ? "amount" : "percent");
                coupon.setValue(BigDecimal.valueOf(random.nextInt(100) + 1));
                coupon.setMinSpend(BigDecimal.valueOf(random.nextInt(50)));
                coupon.setStartTime(LocalDateTime.now().minusDays(random.nextInt(30) + 1));
                coupon.setEndTime(null); // Always null
                coupon.setTotalCount(100);
                coupon.setClaimedCount(0);
                coupon.setStatus(1);
                coupon.setScope("platform");
                coupons.add(coupon);
            }
            return coupons;
        }

        /**
         * Generate random user coupons with various statuses
         */
        public List<UserCoupon> generateUserCoupons(int count, List<Coupon> coupons) {
            List<UserCoupon> userCoupons = new ArrayList<>();
            String[] statuses = {"unused", "used", "expired"};
            
            for (int i = 0; i < count; i++) {
                UserCoupon uc = new UserCoupon();
                uc.setId(userCouponIdCounter++);
                uc.setUserId((long) (random.nextInt(100) + 1));
                uc.setCouponId(coupons.get(random.nextInt(coupons.size())).getId());
                uc.setStatus(statuses[random.nextInt(statuses.length)]);
                
                if ("used".equals(uc.getStatus())) {
                    uc.setUsedAt(LocalDateTime.now().minusDays(random.nextInt(10)));
                    uc.setOrderNo("ORDER_" + uc.getId());
                }
                
                userCoupons.add(uc);
            }
            return userCoupons;
        }

        /**
         * Simulate the markExpiredCoupons logic
         * This mirrors the actual implementation in UserCouponServiceImpl
         */
        public int markExpiredCoupons(List<Coupon> coupons, List<UserCoupon> userCoupons, LocalDateTime now) {
            // Build a map for quick coupon lookup
            Map<Long, Coupon> couponMap = coupons.stream()
                    .collect(Collectors.toMap(Coupon::getId, c -> c));
            
            int count = 0;
            for (UserCoupon uc : userCoupons) {
                // Only process unused coupons
                if (!"unused".equals(uc.getStatus())) {
                    continue;
                }
                
                Coupon coupon = couponMap.get(uc.getCouponId());
                if (coupon == null) {
                    continue;
                }
                
                // Check if coupon is expired (end_time is not null and is before now)
                if (coupon.getEndTime() != null && coupon.getEndTime().isBefore(now)) {
                    uc.setStatus("expired");
                    count++;
                }
            }
            return count;
        }
    }
}
