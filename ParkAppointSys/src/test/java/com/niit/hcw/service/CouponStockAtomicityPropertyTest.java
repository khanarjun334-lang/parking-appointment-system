package com.niit.hcw.service;

import com.niit.hcw.entity.Coupon;
import com.niit.hcw.entity.UserCoupon;
import com.niit.hcw.exception.BusinessException;
import net.jqwik.api.*;
import net.jqwik.api.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.*;

/**
 * Property-Based Tests for Coupon Stock Atomicity
 * 
 * Feature: coupon-and-settlement
 * Property 5: 优惠券库存原子性
 * Validates: Requirements 2.2, 2.6
 */
public class CouponStockAtomicityPropertyTest {
    
    /**
     * Property 5: 优惠券库存原子性
     * 
     * *For any* coupon with total_count > 0, the claimed_count should never exceed total_count,
     * even under concurrent claiming attempts.
     * 
     * Validates: Requirements 2.2, 2.6
     */
    @Property(tries = 100)
    void claimedCount_shouldNeverExceedTotalCount(
            @ForAll @LongRange(min = 1, max = 1000) long couponId,
            @ForAll("validCouponName") String couponName,
            @ForAll @IntRange(min = 1, max = 50) int totalCount,
            @ForAll @IntRange(min = 2, max = 100) int numberOfClaimers
    ) throws InterruptedException {
        // Feature: coupon-and-settlement, Property 5: 优惠券库存原子性
        // Validates: Requirements 2.2, 2.6
        
        // Arrange
        CouponStockTestHelper helper = new CouponStockTestHelper();
        Coupon coupon = createValidCoupon(couponId, couponName, totalCount);
        helper.addCoupon(coupon);
        
        // Act - Simulate concurrent claiming
        ExecutorService executor = Executors.newFixedThreadPool(Math.min(numberOfClaimers, 10));
        CountDownLatch latch = new CountDownLatch(numberOfClaimers);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        
        for (int i = 0; i < numberOfClaimers; i++) {
            final long userId = i + 1;
            executor.submit(() -> {
                try {
                    helper.claim(userId, couponId);
                    successCount.incrementAndGet();
                } catch (BusinessException e) {
                    if (e.getMessage().contains("已领完")) {
                        failCount.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await(10, TimeUnit.SECONDS);
        executor.shutdown();
        
        // Assert - Property: claimed_count should never exceed total_count
        int finalClaimedCount = helper.getClaimedCount(couponId);
        assertThat(finalClaimedCount)
                .as("claimed_count should never exceed total_count")
                .isLessThanOrEqualTo(totalCount);
        
        // Assert - Success count should equal claimed count
        assertThat(successCount.get())
                .as("success count should equal claimed count")
                .isEqualTo(finalClaimedCount);
        
        // Assert - Total attempts should equal success + fail
        assertThat(successCount.get() + failCount.get())
                .as("total attempts should be accounted for")
                .isLessThanOrEqualTo(numberOfClaimers);
    }
    
    /**
     * Property 5 Extension: Unlimited stock coupon
     * 
     * *For any* coupon with total_count = -1 (unlimited), 
     * all claiming attempts should succeed.
     * 
     * Validates: Requirements 2.2
     */
    @Property(tries = 100)
    void unlimitedStockCoupon_allClaimsShouldSucceed(
            @ForAll @LongRange(min = 1, max = 1000) long couponId,
            @ForAll("validCouponName") String couponName,
            @ForAll @IntRange(min = 1, max = 50) int numberOfClaimers
    ) throws InterruptedException {
        // Feature: coupon-and-settlement, Property 5: 优惠券库存原子性
        // Validates: Requirements 2.2
        
        // Arrange - Create unlimited stock coupon (total_count = -1)
        CouponStockTestHelper helper = new CouponStockTestHelper();
        Coupon coupon = createValidCoupon(couponId, couponName, -1);
        helper.addCoupon(coupon);
        
        // Act - All users claim the coupon
        ExecutorService executor = Executors.newFixedThreadPool(Math.min(numberOfClaimers, 10));
        CountDownLatch latch = new CountDownLatch(numberOfClaimers);
        AtomicInteger successCount = new AtomicInteger(0);
        
        for (int i = 0; i < numberOfClaimers; i++) {
            final long userId = i + 1;
            executor.submit(() -> {
                try {
                    helper.claim(userId, couponId);
                    successCount.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await(10, TimeUnit.SECONDS);
        executor.shutdown();
        
        // Assert - Property: All claims should succeed for unlimited stock
        assertThat(successCount.get())
                .as("all claims should succeed for unlimited stock coupon")
                .isEqualTo(numberOfClaimers);
    }
    
    /**
     * Property 5 Extension: Stock exhaustion
     * 
     * *For any* coupon with total_count > 0, when exactly total_count users claim,
     * all should succeed and claimed_count should equal total_count.
     * 
     * Validates: Requirements 2.2, 2.6
     */
    @Property(tries = 100)
    void exactStockClaiming_allShouldSucceed(
            @ForAll @LongRange(min = 1, max = 1000) long couponId,
            @ForAll("validCouponName") String couponName,
            @ForAll @IntRange(min = 1, max = 50) int totalCount
    ) throws InterruptedException {
        // Feature: coupon-and-settlement, Property 5: 优惠券库存原子性
        // Validates: Requirements 2.2, 2.6
        
        // Arrange
        CouponStockTestHelper helper = new CouponStockTestHelper();
        Coupon coupon = createValidCoupon(couponId, couponName, totalCount);
        helper.addCoupon(coupon);
        
        // Act - Exactly total_count users claim
        ExecutorService executor = Executors.newFixedThreadPool(Math.min(totalCount, 10));
        CountDownLatch latch = new CountDownLatch(totalCount);
        AtomicInteger successCount = new AtomicInteger(0);
        
        for (int i = 0; i < totalCount; i++) {
            final long userId = i + 1;
            executor.submit(() -> {
                try {
                    helper.claim(userId, couponId);
                    successCount.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await(10, TimeUnit.SECONDS);
        executor.shutdown();
        
        // Assert - Property: All claims should succeed
        assertThat(successCount.get())
                .as("all claims should succeed when claiming exactly total_count")
                .isEqualTo(totalCount);
        
        // Assert - claimed_count should equal total_count
        assertThat(helper.getClaimedCount(couponId))
                .as("claimed_count should equal total_count")
                .isEqualTo(totalCount);
    }
    
    // ==================== Arbitrary Providers ====================
    
    @Provide
    Arbitrary<String> validCouponName() {
        return Arbitraries.strings()
                .alpha()
                .ofMinLength(1)
                .ofMaxLength(20)
                .map(s -> "库存测试券_" + s);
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
     * Test helper that simulates atomic stock management
     * without database dependencies for pure property testing
     */
    static class CouponStockTestHelper {
        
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
            
            // 3. Check if already claimed
            String key = userId + ":" + couponId;
            if (userCoupons.containsKey(key)) {
                throw new BusinessException("已领取过该优惠券");
            }
            
            // 4. Atomic increment with stock check (simulates SQL UPDATE with WHERE clause)
            AtomicInteger claimedCount = claimedCounts.get(couponId);
            int totalCount = coupon.getTotalCount();
            
            if (totalCount != -1) {
                // Limited stock - use CAS for atomic increment
                while (true) {
                    int currentClaimed = claimedCount.get();
                    if (currentClaimed >= totalCount) {
                        throw new BusinessException("优惠券已领完");
                    }
                    if (claimedCount.compareAndSet(currentClaimed, currentClaimed + 1)) {
                        break;
                    }
                }
            } else {
                // Unlimited stock
                claimedCount.incrementAndGet();
            }
            
            // 5. Create user coupon record atomically
            UserCoupon uc = new UserCoupon();
            uc.setId(System.nanoTime());
            uc.setUserId(userId);
            uc.setCouponId(couponId);
            uc.setStatus("unused");
            
            UserCoupon existing = userCoupons.putIfAbsent(key, uc);
            if (existing != null) {
                // Rollback claimed count
                claimedCount.decrementAndGet();
                throw new BusinessException("已领取过该优惠券");
            }
            
            return uc;
        }
        
        public int getClaimedCount(Long couponId) {
            AtomicInteger count = claimedCounts.get(couponId);
            return count != null ? count.get() : 0;
        }
    }
}
