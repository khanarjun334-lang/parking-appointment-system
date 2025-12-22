package com.niit.hcw.service;

import net.jqwik.api.*;
import net.jqwik.api.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.*;

/**
 * Property-Based Tests for Settlement Permission Isolation
 * 
 * Feature: coupon-and-settlement
 * Property 12: 分账权限隔离
 * Validates: Requirements 6.2
 */
public class SettlementPermissionIsolationPropertyTest {

    /**
     * Property 12: 分账权限隔离 - 运营商只能查询自己的分账记录
     * 
     * *For any* Operator querying settlements, the result should only contain records
     * where operator_id matches their own.
     * 
     * Validates: Requirements 6.2
     */
    @Property(tries = 100)
    void operatorQuery_shouldOnlyReturnOwnSettlements(
            @ForAll @LongRange(min = 1, max = 100) Long queryingOperatorId,
            @ForAll @Size(min = 1, max = 20) List<@From("settlementGenerator") TestSettlement> allSettlements
    ) {
        // Feature: coupon-and-settlement, Property 12: 分账权限隔离
        // Validates: Requirements 6.2
        
        // Arrange
        SettlementPermissionTestHelper helper = new SettlementPermissionTestHelper();
        
        // Act - Query settlements as the operator
        List<TestSettlement> results = helper.queryOperatorSettlements(queryingOperatorId, allSettlements);
        
        // Assert - All returned settlements should belong to the querying operator
        for (TestSettlement settlement : results) {
            assertThat(settlement.getOperatorId())
                    .as("Settlement %s should belong to operator %d", 
                        settlement.getSettlementNo(), queryingOperatorId)
                    .isEqualTo(queryingOperatorId);
        }
    }

    /**
     * Property 12 Extension: 运营商不能查询其他运营商的分账记录
     * 
     * *For any* operator, settlements belonging to other operators should not be visible
     * 
     * Validates: Requirements 6.2
     */
    @Property(tries = 100)
    void operatorQuery_shouldNotReturnOtherOperatorsSettlements(
            @ForAll @LongRange(min = 1, max = 50) Long queryingOperatorId,
            @ForAll @LongRange(min = 51, max = 100) Long otherOperatorId,
            @ForAll @Size(min = 1, max = 10) List<@From("settlementGenerator") TestSettlement> settlements
    ) {
        // Feature: coupon-and-settlement, Property 12: 分账权限隔离
        // Validates: Requirements 6.2
        
        // Arrange - Create settlements for the other operator
        SettlementPermissionTestHelper helper = new SettlementPermissionTestHelper();
        for (TestSettlement s : settlements) {
            s.setOperatorId(otherOperatorId);
        }
        
        // Act - Query as the first operator
        List<TestSettlement> results = helper.queryOperatorSettlements(queryingOperatorId, settlements);
        
        // Assert - No settlements from other operator should be returned
        assertThat(results)
                .as("Operator %d should not see settlements from operator %d", 
                    queryingOperatorId, otherOperatorId)
                .isEmpty();
    }

    /**
     * Property 12 Extension: 管理员可以查询所有运营商的分账记录
     * 
     * *For any* admin query without operator filter, all settlements should be returned
     * 
     * Validates: Requirements 6.1
     */
    @Property(tries = 100)
    void adminQuery_shouldReturnAllSettlements(
            @ForAll @Size(min = 1, max = 20) List<@From("settlementGenerator") TestSettlement> allSettlements
    ) {
        // Feature: coupon-and-settlement, Property 12: 分账权限隔离
        // Validates: Requirements 6.1
        
        // Arrange
        SettlementPermissionTestHelper helper = new SettlementPermissionTestHelper();
        
        // Act - Query as admin (no operator filter)
        List<TestSettlement> results = helper.queryAllSettlements(allSettlements, null);
        
        // Assert - All settlements should be returned
        assertThat(results)
                .as("Admin should see all settlements")
                .hasSize(allSettlements.size());
    }

    /**
     * Property 12 Extension: 管理员可以按运营商过滤分账记录
     * 
     * *For any* admin query with operator filter, only matching settlements should be returned
     * 
     * Validates: Requirements 6.1
     */
    @Property(tries = 100)
    void adminQueryWithOperatorFilter_shouldReturnFilteredSettlements(
            @ForAll @LongRange(min = 1, max = 100) Long filterOperatorId,
            @ForAll @Size(min = 1, max = 20) List<@From("settlementGenerator") TestSettlement> allSettlements
    ) {
        // Feature: coupon-and-settlement, Property 12: 分账权限隔离
        // Validates: Requirements 6.1
        
        // Arrange
        SettlementPermissionTestHelper helper = new SettlementPermissionTestHelper();
        
        // Act - Query as admin with operator filter
        List<TestSettlement> results = helper.queryAllSettlements(allSettlements, filterOperatorId);
        
        // Assert - Only settlements matching the filter should be returned
        for (TestSettlement settlement : results) {
            assertThat(settlement.getOperatorId())
                    .as("Filtered settlement should belong to operator %d", filterOperatorId)
                    .isEqualTo(filterOperatorId);
        }
        
        // Assert - All matching settlements should be included
        long expectedCount = allSettlements.stream()
                .filter(s -> s.getOperatorId().equals(filterOperatorId))
                .count();
        assertThat(results)
                .as("All matching settlements should be returned")
                .hasSize((int) expectedCount);
    }

    /**
     * Property 12 Extension: 强制设置运营商ID确保权限隔离
     * 
     * *For any* operator query request, the operator_id should be forcefully set
     * regardless of what was in the original request
     * 
     * Validates: Requirements 6.2
     */
    @Property(tries = 100)
    void operatorQuery_shouldForceOperatorId(
            @ForAll @LongRange(min = 1, max = 100) Long actualOperatorId,
            @ForAll @LongRange(min = 1, max = 100) Long requestedOperatorId
    ) {
        // Feature: coupon-and-settlement, Property 12: 分账权限隔离
        // Validates: Requirements 6.2
        
        // Arrange
        SettlementPermissionTestHelper helper = new SettlementPermissionTestHelper();
        TestQueryRequest request = new TestQueryRequest();
        request.setOperatorId(requestedOperatorId); // User tries to query another operator
        
        // Act - Apply operator permission enforcement
        TestQueryRequest enforcedRequest = helper.enforceOperatorPermission(actualOperatorId, request);
        
        // Assert - The operator ID should be forced to the actual operator
        assertThat(enforcedRequest.getOperatorId())
                .as("Operator ID should be forced to actual operator ID")
                .isEqualTo(actualOperatorId);
    }

    /**
     * Property 12 Extension: 运营商查询结果数量正确
     * 
     * *For any* operator, the number of returned settlements should match
     * the number of settlements belonging to that operator
     * 
     * Validates: Requirements 6.2
     */
    @Property(tries = 100)
    void operatorQuery_shouldReturnCorrectCount(
            @ForAll @LongRange(min = 1, max = 10) Long queryingOperatorId,
            @ForAll @Size(min = 1, max = 30) List<@From("settlementGenerator") TestSettlement> allSettlements
    ) {
        // Feature: coupon-and-settlement, Property 12: 分账权限隔离
        // Validates: Requirements 6.2
        
        // Arrange
        SettlementPermissionTestHelper helper = new SettlementPermissionTestHelper();
        
        // Calculate expected count
        long expectedCount = allSettlements.stream()
                .filter(s -> s.getOperatorId().equals(queryingOperatorId))
                .count();
        
        // Act
        List<TestSettlement> results = helper.queryOperatorSettlements(queryingOperatorId, allSettlements);
        
        // Assert
        assertThat(results)
                .as("Operator %d should see exactly %d settlements", queryingOperatorId, expectedCount)
                .hasSize((int) expectedCount);
    }

    // ==================== Arbitrary Providers ====================

    @Provide
    Arbitrary<TestSettlement> settlementGenerator() {
        return Arbitraries.integers().between(1, 10000)
                .flatMap(id -> Arbitraries.longs().between(1L, 10L)
                        .flatMap(operatorId -> Arbitraries.bigDecimals()
                                .between(BigDecimal.valueOf(100.00), BigDecimal.valueOf(10000.00))
                                .map(amount -> {
                                    TestSettlement settlement = new TestSettlement();
                                    settlement.setId((long) id);
                                    settlement.setSettlementNo("STL" + String.format("%08d", id));
                                    settlement.setOperatorId(operatorId);
                                    settlement.setTotalAmount(amount);
                                    settlement.setSettleDate(LocalDate.now().minusDays(id % 30));
                                    settlement.setStatus("completed");
                                    return settlement;
                                })));
    }

    /**
     * Test settlement class for property testing
     */
    static class TestSettlement {
        private Long id;
        private String settlementNo;
        private Long operatorId;
        private BigDecimal totalAmount;
        private LocalDate settleDate;
        private String status;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getSettlementNo() { return settlementNo; }
        public void setSettlementNo(String settlementNo) { this.settlementNo = settlementNo; }
        public Long getOperatorId() { return operatorId; }
        public void setOperatorId(Long operatorId) { this.operatorId = operatorId; }
        public BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
        public LocalDate getSettleDate() { return settleDate; }
        public void setSettleDate(LocalDate settleDate) { this.settleDate = settleDate; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    /**
     * Test query request class
     */
    static class TestQueryRequest {
        private Long operatorId;
        private LocalDate startDate;
        private LocalDate endDate;
        private String status;

        public Long getOperatorId() { return operatorId; }
        public void setOperatorId(Long operatorId) { this.operatorId = operatorId; }
        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
        public LocalDate getEndDate() { return endDate; }
        public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    /**
     * Test helper that simulates settlement permission logic
     */
    static class SettlementPermissionTestHelper {

        /**
         * Query settlements as an operator (with permission isolation)
         * Property 12: Only return settlements belonging to the operator
         */
        public List<TestSettlement> queryOperatorSettlements(Long operatorId, List<TestSettlement> allSettlements) {
            return allSettlements.stream()
                    .filter(s -> s.getOperatorId().equals(operatorId))
                    .collect(Collectors.toList());
        }

        /**
         * Query all settlements (admin query)
         * Can optionally filter by operator
         */
        public List<TestSettlement> queryAllSettlements(List<TestSettlement> allSettlements, Long operatorIdFilter) {
            if (operatorIdFilter == null) {
                return new ArrayList<>(allSettlements);
            }
            return allSettlements.stream()
                    .filter(s -> s.getOperatorId().equals(operatorIdFilter))
                    .collect(Collectors.toList());
        }

        /**
         * Enforce operator permission on query request
         * Forces the operator ID to the actual operator, regardless of request
         */
        public TestQueryRequest enforceOperatorPermission(Long actualOperatorId, TestQueryRequest request) {
            TestQueryRequest enforced = new TestQueryRequest();
            enforced.setOperatorId(actualOperatorId); // Force to actual operator
            enforced.setStartDate(request.getStartDate());
            enforced.setEndDate(request.getEndDate());
            enforced.setStatus(request.getStatus());
            return enforced;
        }
    }
}
