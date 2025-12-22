package com.niit.hcw.service;

import com.niit.hcw.entity.Coupon;
import net.jqwik.api.*;
import net.jqwik.api.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.*;

/**
 * Property-Based Tests for Claimable Coupons Filtering
 * 
 * Feature: coupon-and-settlement
 * Property 3: 可领取优惠券过滤正确性
 * Validates: Requirements 1.4, 2.1
 */
public class ClaimableCouponsPropertyTest {
    
    /**
     * Property 3: 可领取优惠券过滤正确性
     * 
     * *For any* parking lot and user, the list of claimable coupons should include 
     * all platform-level coupons plus operator-level coupons where the operator owns the parking lot.
     * 
     * Validates: Requirements 1.4, 2.1
     */
    @Property(tries = 100)
    void claimableCoupons_shouldIncludePlatformAndMatchingOperatorCoupons(
            @ForAll @LongRange(min = 1, max = 100) long userId,
            @ForAll @LongRange(min = 1, max = 50) long lotId,
            @ForAll @LongRange(min = 1, max = 10) long lotOperatorId,
            @ForAll("couponList") List<TestCoupon> allCoupons,
            @ForAll("claimedCouponIds") Set<Long> claimedIds
    ) {
        // Feature: coupon-and-settlement, Property 3: 可领取优惠券过滤正确性
        // Validates: Requirements 1.4, 2.1
        
        // Arrange
        ClaimableCouponsTestHelper helper = new ClaimableCouponsTestHelper();
        helper.setAllCoupons(allCoupons);
        helper.setClaimedCouponIds(userId, claimedIds);
        helper.setLotOperatorId(lotId, lotOperatorId);
        
        // Act
        List<TestCoupon> claimableCoupons = helper.getClaimableCoupons(userId, lotId);
        
        // Assert - Property: All returned coupons should be either platform-level OR operator-level matching the lot's operator
        for (TestCoupon coupon : claimableCoupons) {
            boolean isPlatform = "platform".equals(coupon.scope);
            boolean isMatchingOperator = "operator".equals(coupon.scope) && 
                                         coupon.operatorId != null && 
                                         coupon.operatorId.equals(lotOperatorId);
            
            assertThat(isPlatform || isMatchingOperator)
                .as("Coupon %d should be platform-level or matching operator-level", coupon.id)
                .isTrue();
        }
        
        // Assert - Property: No claimed coupons should be in the result
        Set<Long> claimableIds = claimableCoupons.stream()
            .map(c -> c.id)
            .collect(Collectors.toSet());
        
        for (Long claimedId : claimedIds) {
            assertThat(claimableIds)
                .as("Claimed coupon %d should not be in claimable list", claimedId)
                .doesNotContain(claimedId);
        }
    }
    
    /**
     * Property: All valid platform coupons should be claimable
     * 
     * *For any* valid platform coupon (within validity period, has stock, not claimed),
     * it should appear in the claimable list regardless of the parking lot.
     * 
     * Validates: Requirements 1.4
     */
    @Property(tries = 100)
    void validPlatformCoupons_shouldAlwaysBeClaimable(
            @ForAll @LongRange(min = 1, max = 100) long userId,
            @ForAll @LongRange(min = 1, max = 50) long lotId,
            @ForAll @LongRange(min = 1, max = 10) long lotOperatorId,
            @ForAll("validPlatformCoupon") TestCoupon platformCoupon
    ) {
        // Feature: coupon-and-settlement, Property 3: 可领取优惠券过滤正确性
        // Validates: Requirements 1.4
        
        // Arrange
        ClaimableCouponsTestHelper helper = new ClaimableCouponsTestHelper();
        helper.setAllCoupons(Collections.singletonList(platformCoupon));
        helper.setClaimedCouponIds(userId, Collections.emptySet());
        helper.setLotOperatorId(lotId, lotOperatorId);
        
        // Act
        List<TestCoupon> claimableCoupons = helper.getClaimableCoupons(userId, lotId);
        
        // Assert - Property: Valid platform coupon should be in the claimable list
        assertThat(claimableCoupons)
            .as("Valid platform coupon should be claimable")
            .anyMatch(c -> c.id.equals(platformCoupon.id));
    }
    
    /**
     * Property: Operator coupons for different operators should not be claimable
     * 
     * *For any* operator coupon where the operator does not own the parking lot,
     * it should NOT appear in the claimable list.
     * 
     * Validates: Requirements 1.4
     */
    @Property(tries = 100)
    void operatorCouponsForDifferentOperator_shouldNotBeClaimable(
            @ForAll @LongRange(min = 1, max = 100) long userId,
            @ForAll @LongRange(min = 1, max = 50) long lotId,
            @ForAll @LongRange(min = 1, max = 5) long lotOperatorId,
            @ForAll @LongRange(min = 6, max = 10) long differentOperatorId
    ) {
        // Feature: coupon-and-settlement, Property 3: 可领取优惠券过滤正确性
        // Validates: Requirements 1.4
        
        // Arrange
        TestCoupon operatorCoupon = createValidOperatorCoupon(1L, differentOperatorId);
        
        ClaimableCouponsTestHelper helper = new ClaimableCouponsTestHelper();
        helper.setAllCoupons(Collections.singletonList(operatorCoupon));
        helper.setClaimedCouponIds(userId, Collections.emptySet());
        helper.setLotOperatorId(lotId, lotOperatorId);
        
        // Act
        List<TestCoupon> claimableCoupons = helper.getClaimableCoupons(userId, lotId);
        
        // Assert - Property: Operator coupon for different operator should NOT be claimable
        assertThat(claimableCoupons)
            .as("Operator coupon for different operator should not be claimable")
            .noneMatch(c -> c.id.equals(operatorCoupon.id));
    }
    
    /**
     * Property: Expired coupons should not be claimable
     * 
     * *For any* coupon that has expired (endTime < now),
     * it should NOT appear in the claimable list.
     * 
     * Validates: Requirements 2.1
     */
    @Property(tries = 100)
    void expiredCoupons_shouldNotBeClaimable(
            @ForAll @LongRange(min = 1, max = 100) long userId,
            @ForAll @LongRange(min = 1, max = 50) long lotId,
            @ForAll @LongRange(min = 1, max = 10) long lotOperatorId,
            @ForAll("expiredCoupon") TestCoupon expiredCoupon
    ) {
        // Feature: coupon-and-settlement, Property 3: 可领取优惠券过滤正确性
        // Validates: Requirements 2.1
        
        // Arrange
        ClaimableCouponsTestHelper helper = new ClaimableCouponsTestHelper();
        helper.setAllCoupons(Collections.singletonList(expiredCoupon));
        helper.setClaimedCouponIds(userId, Collections.emptySet());
        helper.setLotOperatorId(lotId, lotOperatorId);
        
        // Act
        List<TestCoupon> claimableCoupons = helper.getClaimableCoupons(userId, lotId);
        
        // Assert - Property: Expired coupon should NOT be claimable
        assertThat(claimableCoupons)
            .as("Expired coupon should not be claimable")
            .noneMatch(c -> c.id.equals(expiredCoupon.id));
    }
    
    /**
     * Property: Out of stock coupons should not be claimable
     * 
     * *For any* coupon where claimedCount >= totalCount (and totalCount != -1),
     * it should NOT appear in the claimable list.
     * 
     * Validates: Requirements 2.1
     */
    @Property(tries = 100)
    void outOfStockCoupons_shouldNotBeClaimable(
            @ForAll @LongRange(min = 1, max = 100) long userId,
            @ForAll @LongRange(min = 1, max = 50) long lotId,
            @ForAll @LongRange(min = 1, max = 10) long lotOperatorId,
            @ForAll("outOfStockCoupon") TestCoupon outOfStockCoupon
    ) {
        // Feature: coupon-and-settlement, Property 3: 可领取优惠券过滤正确性
        // Validates: Requirements 2.1
        
        // Arrange
        ClaimableCouponsTestHelper helper = new ClaimableCouponsTestHelper();
        helper.setAllCoupons(Collections.singletonList(outOfStockCoupon));
        helper.setClaimedCouponIds(userId, Collections.emptySet());
        helper.setLotOperatorId(lotId, lotOperatorId);
        
        // Act
        List<TestCoupon> claimableCoupons = helper.getClaimableCoupons(userId, lotId);
        
        // Assert - Property: Out of stock coupon should NOT be claimable
        assertThat(claimableCoupons)
            .as("Out of stock coupon should not be claimable")
            .noneMatch(c -> c.id.equals(outOfStockCoupon.id));
    }
    
    // ==================== Arbitrary Providers ====================
    
    @Provide
    Arbitrary<List<TestCoupon>> couponList() {
        return Arbitraries.integers().between(0, 20)
            .flatMap(size -> {
                if (size == 0) {
                    return Arbitraries.just(Collections.emptyList());
                }
                return Arbitraries.integers().between(1, size)
                    .flatMap(count -> {
                        List<Arbitrary<TestCoupon>> couponArbitraries = new ArrayList<>();
                        for (int i = 0; i < count; i++) {
                            final long id = i + 1;
                            couponArbitraries.add(randomCoupon(id));
                        }
                        return Combinators.combine(couponArbitraries).as(list -> list);
                    });
            });
    }
    
    private Arbitrary<TestCoupon> randomCoupon(long id) {
        return Combinators.combine(
            Arbitraries.of("platform", "operator"),
            Arbitraries.longs().between(1L, 10L),
            Arbitraries.integers().between(0, 1),
            Arbitraries.integers().between(-1, 100),
            Arbitraries.integers().between(0, 50),
            Arbitraries.integers().between(-30, 30),
            Arbitraries.integers().between(1, 60)
        ).as((scope, operatorId, status, totalCount, claimedCount, startDaysOffset, durationDays) -> {
            TestCoupon coupon = new TestCoupon();
            coupon.id = id;
            coupon.scope = scope;
            coupon.operatorId = "operator".equals(scope) ? operatorId : null;
            coupon.status = status;
            coupon.totalCount = totalCount;
            coupon.claimedCount = claimedCount;
            coupon.startTime = LocalDateTime.now().plusDays(startDaysOffset);
            coupon.endTime = coupon.startTime.plusDays(durationDays);
            return coupon;
        });
    }
    
    @Provide
    Arbitrary<Set<Long>> claimedCouponIds() {
        return Arbitraries.longs().between(1L, 20L)
            .set().ofMaxSize(10);
    }
    
    @Provide
    Arbitrary<TestCoupon> validPlatformCoupon() {
        return Arbitraries.longs().between(1L, 1000L)
            .map(id -> {
                TestCoupon coupon = new TestCoupon();
                coupon.id = id;
                coupon.scope = "platform";
                coupon.operatorId = null;
                coupon.status = 1;
                coupon.totalCount = -1; // unlimited
                coupon.claimedCount = 0;
                coupon.startTime = LocalDateTime.now().minusDays(1);
                coupon.endTime = LocalDateTime.now().plusDays(30);
                return coupon;
            });
    }
    
    @Provide
    Arbitrary<TestCoupon> expiredCoupon() {
        return Arbitraries.longs().between(1L, 1000L)
            .map(id -> {
                TestCoupon coupon = new TestCoupon();
                coupon.id = id;
                coupon.scope = "platform";
                coupon.operatorId = null;
                coupon.status = 1;
                coupon.totalCount = -1;
                coupon.claimedCount = 0;
                coupon.startTime = LocalDateTime.now().minusDays(30);
                coupon.endTime = LocalDateTime.now().minusDays(1); // expired
                return coupon;
            });
    }
    
    @Provide
    Arbitrary<TestCoupon> outOfStockCoupon() {
        return Combinators.combine(
            Arbitraries.longs().between(1L, 1000L),
            Arbitraries.integers().between(1, 100)
        ).as((id, totalCount) -> {
            TestCoupon coupon = new TestCoupon();
            coupon.id = id;
            coupon.scope = "platform";
            coupon.operatorId = null;
            coupon.status = 1;
            coupon.totalCount = totalCount;
            coupon.claimedCount = totalCount; // out of stock
            coupon.startTime = LocalDateTime.now().minusDays(1);
            coupon.endTime = LocalDateTime.now().plusDays(30);
            return coupon;
        });
    }
    
    // ==================== Helper Methods ====================
    
    private TestCoupon createValidOperatorCoupon(Long id, Long operatorId) {
        TestCoupon coupon = new TestCoupon();
        coupon.id = id;
        coupon.scope = "operator";
        coupon.operatorId = operatorId;
        coupon.status = 1;
        coupon.totalCount = -1;
        coupon.claimedCount = 0;
        coupon.startTime = LocalDateTime.now().minusDays(1);
        coupon.endTime = LocalDateTime.now().plusDays(30);
        return coupon;
    }
    
    // ==================== Test Data Classes ====================
    
    static class TestCoupon {
        Long id;
        String scope;
        Long operatorId;
        Integer status;
        Integer totalCount;
        Integer claimedCount;
        LocalDateTime startTime;
        LocalDateTime endTime;
    }
    
    /**
     * Test helper that simulates CouponService.getClaimableCoupons logic
     * without database dependencies for pure property testing
     */
    static class ClaimableCouponsTestHelper {
        private List<TestCoupon> allCoupons = new ArrayList<>();
        private Map<Long, Set<Long>> userClaimedCoupons = new HashMap<>();
        private Map<Long, Long> lotOperatorMap = new HashMap<>();
        
        void setAllCoupons(List<TestCoupon> coupons) {
            this.allCoupons = coupons;
        }
        
        void setClaimedCouponIds(Long userId, Set<Long> couponIds) {
            this.userClaimedCoupons.put(userId, couponIds);
        }
        
        void setLotOperatorId(Long lotId, Long operatorId) {
            this.lotOperatorMap.put(lotId, operatorId);
        }
        
        List<TestCoupon> getClaimableCoupons(Long userId, Long lotId) {
            LocalDateTime now = LocalDateTime.now();
            Set<Long> claimedIds = userClaimedCoupons.getOrDefault(userId, Collections.emptySet());
            Long lotOperatorId = lotOperatorMap.get(lotId);
            
            return allCoupons.stream()
                .filter(c -> c.status == 1) // enabled
                .filter(c -> c.startTime != null && !now.isBefore(c.startTime)) // started
                .filter(c -> c.endTime != null && !now.isAfter(c.endTime)) // not expired
                .filter(c -> c.totalCount == -1 || c.totalCount > c.claimedCount) // has stock
                .filter(c -> !claimedIds.contains(c.id)) // not claimed
                .filter(c -> {
                    // scope filter
                    if ("platform".equals(c.scope)) {
                        return true;
                    } else if ("operator".equals(c.scope)) {
                        return lotOperatorId != null && lotOperatorId.equals(c.operatorId);
                    }
                    return false;
                })
                .collect(Collectors.toList());
        }
    }
}
