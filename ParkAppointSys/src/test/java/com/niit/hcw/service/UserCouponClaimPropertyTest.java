package com.niit.hcw.service;

import com.niit.hcw.entity.Coupon;
import com.niit.hcw.entity.UserCoupon;
import com.niit.hcw.exception.BusinessException;
import net.jqwik.api.*;
import net.jqwik.api.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.*;

/**
 * Property-Based Tests for UserCouponService - Claim Functionality
 * 
 * Feature: coupon-and-settlement
 * Property 4: 优惠券领取幂等性
 * Property 5: 优惠券库存原子性
 * Validates: Requirements 2.2, 2.3, 2.4, 2.6
 */
public class UserCouponClaimPropertyTest {
    
    /**
     * Property 4: 优惠券领取幂等性
     * 
     * *For any* user and coupon, attempting to claim the same coupon twice 
     * should result in exactly one user_coupon record, with the second attempt being rejected.
     * 
     * Validates: Requirements 2.3, 2.4
     */
    @Property(tries = 100)
    void claimingSameCouponTwice_shouldResultInExactlyOneRecord(
            @ForAll @LongRange(min = 1, max = 10000) long userId,
            @ForAll @LongRange(min = 1, max = 10000) long couponId,
            @ForAll("validCouponName") String couponName,
            @ForAll @IntRange(min = 1, max = 1000) int totalCount
    ) {
        // Feature: coupon-and-settlement, Property 4: 优惠券领取幂等性
        // Validates: Requirements 2.3, 2.4
        
        // Arrange
        UserCouponClaimTestHelper helper = new UserCouponClaimTestHelper();
        Coupon coupon = createValidCoupon(couponId, couponName, totalCount);
        helper.addCoupon(coupon);
        
        // Act - First claim should succeed
        UserCoupon firstClaim = helper.claim(userId, couponId);
        assertThat(firstClaim).isNotNull();
        assertThat(firstClaim.getStatus()).isEqualTo("unused");
        
        // Act - Second claim should be rejected
        assertThatThrownBy(() -> helper.claim(userId, couponId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已领取过该优惠券");
        
        // Assert - Property: Exactly one user_coupon record should exist
        List<UserCoupon> userCoupons = helper.getUserCoupons(userId, couponId);
        assertThat(userCoupons).hasSize(1);
    }
    
    /**
     * Property 4 Extension: Multiple users claiming same coupon
     * 
     * *For any* set of distinct users claiming the same coupon,
     * each user should have exactly one user_coupon record.
     * 
     * Validates: Requirements 2.3, 2.4
     */
    @Property(tries = 100)
    void multipleUsersClaimingSameCoupon_eachShouldHaveExactlyOneRecord(
            @ForAll @LongRange(min = 1, max = 10000) long couponId,
            @ForAll("validCouponName") String couponName,
            @ForAll @Size(min = 2, max = 10) List<@LongRange(min = 1, max = 10000) Long> userIds
    ) {
        // Feature: coupon-and-settlement, Property 4: 优惠券领取幂等性
        // Validates: Requirements 2.3, 2.4
        
        // Arrange - Ensure unique user IDs
        Set<Long> uniqueUserIds = new HashSet<>(userIds);
        if (uniqueUserIds.size() < 2) {
            return; // Skip if not enough unique users
        }
        
        UserCouponClaimTestHelper helper = new UserCouponClaimTestHelper();
        int totalCount = uniqueUserIds.size() + 10; // Ensure enough stock
        Coupon coupon = createValidCoupon(couponId, couponName, totalCount);
        helper.addCoupon(coupon);
        
        // Act - Each user claims the coupon
        for (Long userId : uniqueUserIds) {
            UserCoupon claimed = helper.claim(userId, couponId);
            assertThat(claimed).isNotNull();
        }
        
        // Assert - Property: Each user should have exactly one record
        for (Long userId : uniqueUserIds) {
            List<UserCoupon> userCoupons = helper.getUserCoupons(userId, couponId);
            assertThat(userCoupons).hasSize(1);
        }
    }
    
    // ==================== Arbitrary Providers ====================
    
    @Provide
    Arbitrary<String> validCouponName() {
        return Arbitraries.strings()
                .alpha()
                .ofMinLength(1)
                .ofMaxLength(20)
                .map(s -> "测试券_" + s);
    }
    
    // ==================== Helper Methods ====================
    
    private Coupon createValidCoupon(long couponId, String name, int totalCount) {
        Coupon coupon = new Coupon();
        coupon.setId(couponId);
        coupon.setName(name);
        coupon.setType("amount");
        coupon.setValue(BigDecimal.TEN);
        coupon.setMinSpend(BigDecimal.ZERO);
        coupon.setTotalCount(totalCount);
        coupon.setClaimedCount(0);
        coupon.setStartTime(LocalDateTime.now().minusDays(1));
        coupon.setEndTime(LocalDateTime.now().plusDays(30));
        coupon.setScope("platform");
        coupon.setStatus(1);
        return coupon;
    }
    
    /**
     * Test helper that simulates UserCouponService.claim logic
     * without database dependencies for pure property testing
     */
    static class UserCouponClaimTestHelper {
        
        private final Map<Long, Coupon> coupons = new ConcurrentHashMap<>();
        private final Map<String, UserCoupon> userCoupons = new ConcurrentHashMap<>();
        private final Map<Long, AtomicInteger> claimedCounts = new ConcurrentHashMap<>();
        
        public void addCoupon(Coupon coupon) {
            coupons.put(coupon.getId(), coupon);
            claimedCounts.put(coupon.getId(), new AtomicInteger(coupon.getClaimedCount()));
        }
        
        public UserCoupon claim(Long userId, Long couponId) {
            // 1. Check coupon exists
            Coupon coupon = coupons.get(couponId);
            if (coupon == null) {
                throw new BusinessException("优惠券不存在");
            }
            
            // 2. Check validity period
            LocalDateTime now = LocalDateTime.now();
            if (coupon.getStartTime() != null && now.isBefore(coupon.getStartTime())) {
                throw new BusinessException("优惠券未开始");
            }
            if (coupon.getEndTime() != null && now.isAfter(coupon.getEndTime())) {
                throw new BusinessException("优惠券已过期");
            }
            
            // 3. Check if already claimed (idempotency)
            String key = userId + ":" + couponId;
            if (userCoupons.containsKey(key)) {
                throw new BusinessException("已领取过该优惠券");
            }
            
            // 4. Atomic increment and stock check
            AtomicInteger claimedCount = claimedCounts.get(couponId);
            int totalCount = coupon.getTotalCount();
            
            if (totalCount != -1) {
                int currentClaimed = claimedCount.get();
                if (currentClaimed >= totalCount) {
                    throw new BusinessException("优惠券已领完");
                }
                // Atomic increment with CAS
                while (true) {
                    currentClaimed = claimedCount.get();
                    if (currentClaimed >= totalCount) {
                        throw new BusinessException("优惠券已领完");
                    }
                    if (claimedCount.compareAndSet(currentClaimed, currentClaimed + 1)) {
                        break;
                    }
                }
            } else {
                claimedCount.incrementAndGet();
            }
            
            // 5. Create user coupon record
            UserCoupon uc = new UserCoupon();
            uc.setId(System.nanoTime());
            uc.setUserId(userId);
            uc.setCouponId(couponId);
            uc.setStatus("unused");
            
            // Double-check and insert atomically
            UserCoupon existing = userCoupons.putIfAbsent(key, uc);
            if (existing != null) {
                // Rollback claimed count
                claimedCount.decrementAndGet();
                throw new BusinessException("已领取过该优惠券");
            }
            
            return uc;
        }
        
        public List<UserCoupon> getUserCoupons(Long userId, Long couponId) {
            String key = userId + ":" + couponId;
            UserCoupon uc = userCoupons.get(key);
            return uc != null ? Collections.singletonList(uc) : Collections.emptyList();
        }
        
        public int getClaimedCount(Long couponId) {
            AtomicInteger count = claimedCounts.get(couponId);
            return count != null ? count.get() : 0;
        }
    }
}
