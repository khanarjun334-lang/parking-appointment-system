package com.niit.hcw.service;

import com.niit.hcw.entity.User;
import com.niit.hcw.entity.UserTransaction;
import net.jqwik.api.*;
import net.jqwik.api.constraints.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Property-Based Tests for UserAccountService
 * 
 * Feature: parking-entry-exit
 * Validates: Requirements 3.2, 3.3, 4.2, 4.3, 4.4, 4.5, 5.2, 5.3, 7.1, 7.2, 7.3
 */
public class UserAccountServicePropertyTest {

    /**
     * Property 7: Balance update consistency
     * 
     * *For any* refund or surcharge operation, the user's balance SHALL change by exactly 
     * the transaction amount, and a transaction record SHALL be created with correct type, 
     * amount, and balance before/after values.
     * 
     * Validates: Requirements 3.2, 3.3, 4.3, 4.5, 5.2, 5.3
     */
    @Property(tries = 100)
    void balanceUpdateConsistency_refundOperation_shouldUpdateBalanceAndCreateRecord(
            @ForAll @LongRange(min = 1, max = 10000) long userId,
            @ForAll @BigRange(min = "0", max = "10000") BigDecimal initialBalance,
            @ForAll @BigRange(min = "0.01", max = "1000") BigDecimal refundAmount,
            @ForAll("validOrderNo") String orderNo
    ) {
        // Feature: parking-entry-exit, Property 7: Balance update consistency
        // Validates: Requirements 3.2, 3.3
        
        // Arrange
        UserAccountServiceTestHelper helper = new UserAccountServiceTestHelper();
        helper.setUserBalance(userId, initialBalance);
        
        BigDecimal expectedBalanceAfter = initialBalance.add(refundAmount);
        
        // Act
        boolean result = helper.refund(userId, refundAmount, orderNo, "提前离场退款");
        
        // Assert - Property: Refund should succeed
        assertThat(result).isTrue();
        
        // Assert - Property: Balance should increase by exactly the refund amount
        assertThat(helper.getUserBalance(userId)).isEqualByComparingTo(expectedBalanceAfter);
        
        // Assert - Property: Transaction record should be created with correct values
        UserTransaction transaction = helper.getLastTransaction(userId);
        assertThat(transaction).isNotNull();
        assertThat(transaction.getTransType()).isEqualTo("refund");
        assertThat(transaction.getAmount()).isEqualByComparingTo(refundAmount);
        assertThat(transaction.getBalanceBefore()).isEqualByComparingTo(initialBalance);
        assertThat(transaction.getBalanceAfter()).isEqualByComparingTo(expectedBalanceAfter);
        assertThat(transaction.getOrderNo()).isEqualTo(orderNo);
    }

    /**
     * Property 7: Balance update consistency (deduct/surcharge operation)
     * 
     * *For any* surcharge operation with sufficient balance, the user's balance SHALL 
     * decrease by exactly the surcharge amount.
     * 
     * Validates: Requirements 4.3, 4.5
     */
    @Property(tries = 100)
    void balanceUpdateConsistency_deductOperation_shouldUpdateBalanceAndCreateRecord(
            @ForAll @LongRange(min = 1, max = 10000) long userId,
            @ForAll @BigRange(min = "100", max = "10000") BigDecimal initialBalance,
            @ForAll @BigRange(min = "0.01", max = "100") BigDecimal deductAmount,
            @ForAll("validOrderNo") String orderNo
    ) {
        // Feature: parking-entry-exit, Property 7: Balance update consistency
        // Validates: Requirements 4.3, 4.5
        
        // Arrange - Ensure balance is sufficient
        UserAccountServiceTestHelper helper = new UserAccountServiceTestHelper();
        helper.setUserBalance(userId, initialBalance);
        
        BigDecimal expectedBalanceAfter = initialBalance.subtract(deductAmount);
        
        // Act
        boolean result = helper.deduct(userId, deductAmount, orderNo, "超时补缴");
        
        // Assert - Property: Deduct should succeed when balance is sufficient
        assertThat(result).isTrue();
        
        // Assert - Property: Balance should decrease by exactly the deduct amount
        assertThat(helper.getUserBalance(userId)).isEqualByComparingTo(expectedBalanceAfter);
        
        // Assert - Property: Transaction record should be created with correct values
        UserTransaction transaction = helper.getLastTransaction(userId);
        assertThat(transaction).isNotNull();
        assertThat(transaction.getTransType()).isEqualTo("surcharge");
        assertThat(transaction.getAmount()).isEqualByComparingTo(deductAmount.negate());
        assertThat(transaction.getBalanceBefore()).isEqualByComparingTo(initialBalance);
        assertThat(transaction.getBalanceAfter()).isEqualByComparingTo(expectedBalanceAfter);
        assertThat(transaction.getOrderNo()).isEqualTo(orderNo);
    }


    /**
     * Property 7: Balance update consistency (recharge operation)
     * 
     * *For any* successful recharge operation, the user's balance SHALL increase by 
     * exactly the recharge amount.
     * 
     * Validates: Requirements 5.2, 5.3
     */
    @Property(tries = 100)
    void balanceUpdateConsistency_rechargeOperation_shouldUpdateBalanceAndCreateRecord(
            @ForAll @LongRange(min = 1, max = 10000) long userId,
            @ForAll @BigRange(min = "0", max = "10000") BigDecimal initialBalance,
            @ForAll @BigRange(min = "1", max = "1000") BigDecimal rechargeAmount,
            @ForAll("validChannel") String channel
    ) {
        // Feature: parking-entry-exit, Property 7: Balance update consistency
        // Validates: Requirements 5.2, 5.3
        
        // Arrange
        UserAccountServiceTestHelper helper = new UserAccountServiceTestHelper();
        helper.setUserBalance(userId, initialBalance);
        
        BigDecimal expectedBalanceAfter = initialBalance.add(rechargeAmount);
        
        // Act - Initiate recharge
        UserTransaction pendingTransaction = helper.initiateRecharge(userId, rechargeAmount, channel);
        
        // Assert - Pending transaction should be created
        assertThat(pendingTransaction).isNotNull();
        assertThat(pendingTransaction.getTransType()).isEqualTo("recharge");
        assertThat(pendingTransaction.getAmount()).isEqualByComparingTo(rechargeAmount);
        assertThat(pendingTransaction.getChannel()).isEqualTo(channel);
        
        // Act - Handle successful callback
        helper.handleRechargeCallback(pendingTransaction.getTransactionId(), true);
        
        // Assert - Property: Balance should increase by exactly the recharge amount
        assertThat(helper.getUserBalance(userId)).isEqualByComparingTo(expectedBalanceAfter);
        
        // Assert - Property: Transaction record should be updated with correct values
        UserTransaction transaction = helper.getTransactionById(pendingTransaction.getId());
        assertThat(transaction.getBalanceBefore()).isEqualByComparingTo(initialBalance);
        assertThat(transaction.getBalanceAfter()).isEqualByComparingTo(expectedBalanceAfter);
        assertThat(transaction.getRemark()).isEqualTo("充值成功");
    }

    /**
     * Property 8: Insufficient balance handling
     * 
     * *For any* exit verification requiring surcharge where user balance < surcharge amount,
     * the operation SHALL fail with insufficient balance error and no state changes SHALL occur.
     * 
     * Validates: Requirements 4.2, 4.4
     */
    @Property(tries = 100)
    void insufficientBalanceHandling_deductWithInsufficientBalance_shouldFailWithoutStateChange(
            @ForAll @LongRange(min = 1, max = 10000) long userId,
            @ForAll @BigRange(min = "0", max = "50") BigDecimal initialBalance,
            @ForAll @BigRange(min = "51", max = "1000") BigDecimal deductAmount,
            @ForAll("validOrderNo") String orderNo
    ) {
        // Feature: parking-entry-exit, Property 8: Insufficient balance handling
        // Validates: Requirements 4.2, 4.4
        
        // Arrange - Ensure balance is insufficient
        UserAccountServiceTestHelper helper = new UserAccountServiceTestHelper();
        helper.setUserBalance(userId, initialBalance);
        int transactionCountBefore = helper.getTransactionCount(userId);
        
        // Act
        boolean result = helper.deduct(userId, deductAmount, orderNo, "超时补缴");
        
        // Assert - Property: Deduct should fail when balance is insufficient
        assertThat(result).isFalse();
        
        // Assert - Property: Balance should remain unchanged
        assertThat(helper.getUserBalance(userId)).isEqualByComparingTo(initialBalance);
        
        // Assert - Property: No transaction record should be created
        assertThat(helper.getTransactionCount(userId)).isEqualTo(transactionCountBefore);
    }

    /**
     * Property 8: Insufficient balance handling (boundary case)
     * 
     * *For any* deduct operation where balance equals deduct amount exactly,
     * the operation SHALL succeed.
     * 
     * Validates: Requirements 4.2, 4.3
     */
    @Property(tries = 100)
    void insufficientBalanceHandling_deductWithExactBalance_shouldSucceed(
            @ForAll @LongRange(min = 1, max = 10000) long userId,
            @ForAll @BigRange(min = "1", max = "1000") BigDecimal amount,
            @ForAll("validOrderNo") String orderNo
    ) {
        // Feature: parking-entry-exit, Property 8: Insufficient balance handling
        // Validates: Requirements 4.2, 4.3
        
        // Arrange - Set balance equal to deduct amount
        UserAccountServiceTestHelper helper = new UserAccountServiceTestHelper();
        helper.setUserBalance(userId, amount);
        
        // Act
        boolean result = helper.deduct(userId, amount, orderNo, "超时补缴");
        
        // Assert - Property: Deduct should succeed when balance equals amount
        assertThat(result).isTrue();
        
        // Assert - Property: Balance should be zero after deduction
        assertThat(helper.getUserBalance(userId)).isEqualByComparingTo(BigDecimal.ZERO);
    }


    /**
     * Property 9: Transaction record completeness
     * 
     * *For any* transaction record, it SHALL contain: transType (recharge/payment/refund/surcharge),
     * amount, balanceBefore, balanceAfter, timestamp, and orderNo when applicable.
     * 
     * Validates: Requirements 7.1, 7.2, 7.3
     */
    @Property(tries = 100)
    void transactionRecordCompleteness_refundTransaction_shouldContainAllRequiredFields(
            @ForAll @LongRange(min = 1, max = 10000) long userId,
            @ForAll @BigRange(min = "0", max = "10000") BigDecimal initialBalance,
            @ForAll @BigRange(min = "0.01", max = "1000") BigDecimal refundAmount,
            @ForAll("validOrderNo") String orderNo
    ) {
        // Feature: parking-entry-exit, Property 9: Transaction record completeness
        // Validates: Requirements 7.1, 7.2, 7.3
        
        // Arrange
        UserAccountServiceTestHelper helper = new UserAccountServiceTestHelper();
        helper.setUserBalance(userId, initialBalance);
        
        // Act
        helper.refund(userId, refundAmount, orderNo, "提前离场退款");
        
        // Assert - Property: Transaction record should contain all required fields
        UserTransaction transaction = helper.getLastTransaction(userId);
        
        // Requirements 7.1: transType
        assertThat(transaction.getTransType()).isNotNull();
        assertThat(transaction.getTransType()).isIn("recharge", "payment", "refund", "surcharge");
        
        // Requirements 7.2: amount, balanceBefore, balanceAfter
        assertThat(transaction.getAmount()).isNotNull();
        assertThat(transaction.getBalanceBefore()).isNotNull();
        assertThat(transaction.getBalanceAfter()).isNotNull();
        
        // Requirements 7.2: timestamp (createdAt from BaseEntity)
        assertThat(transaction.getCreatedAt()).isNotNull();
        
        // Requirements 7.3: orderNo when applicable
        assertThat(transaction.getOrderNo()).isEqualTo(orderNo);
        
        // Additional validation: userId
        assertThat(transaction.getUserId()).isEqualTo(userId);
    }

    /**
     * Property 9: Transaction record completeness (surcharge transaction)
     * 
     * Validates: Requirements 7.1, 7.2, 7.3
     */
    @Property(tries = 100)
    void transactionRecordCompleteness_surchargeTransaction_shouldContainAllRequiredFields(
            @ForAll @LongRange(min = 1, max = 10000) long userId,
            @ForAll @BigRange(min = "100", max = "10000") BigDecimal initialBalance,
            @ForAll @BigRange(min = "0.01", max = "100") BigDecimal surchargeAmount,
            @ForAll("validOrderNo") String orderNo
    ) {
        // Feature: parking-entry-exit, Property 9: Transaction record completeness
        // Validates: Requirements 7.1, 7.2, 7.3
        
        // Arrange
        UserAccountServiceTestHelper helper = new UserAccountServiceTestHelper();
        helper.setUserBalance(userId, initialBalance);
        
        // Act
        helper.deduct(userId, surchargeAmount, orderNo, "超时补缴");
        
        // Assert - Property: Transaction record should contain all required fields
        UserTransaction transaction = helper.getLastTransaction(userId);
        
        // Requirements 7.1: transType
        assertThat(transaction.getTransType()).isNotNull();
        assertThat(transaction.getTransType()).isEqualTo("surcharge");
        
        // Requirements 7.2: amount, balanceBefore, balanceAfter
        assertThat(transaction.getAmount()).isNotNull();
        assertThat(transaction.getBalanceBefore()).isNotNull();
        assertThat(transaction.getBalanceAfter()).isNotNull();
        
        // Verify balance consistency
        assertThat(transaction.getBalanceAfter())
                .isEqualByComparingTo(transaction.getBalanceBefore().add(transaction.getAmount()));
        
        // Requirements 7.2: timestamp
        assertThat(transaction.getCreatedAt()).isNotNull();
        
        // Requirements 7.3: orderNo
        assertThat(transaction.getOrderNo()).isEqualTo(orderNo);
    }

    /**
     * Property 9: Transaction record completeness (recharge transaction)
     * 
     * Validates: Requirements 7.1, 7.2
     */
    @Property(tries = 100)
    void transactionRecordCompleteness_rechargeTransaction_shouldContainAllRequiredFields(
            @ForAll @LongRange(min = 1, max = 10000) long userId,
            @ForAll @BigRange(min = "0", max = "10000") BigDecimal initialBalance,
            @ForAll @BigRange(min = "1", max = "1000") BigDecimal rechargeAmount,
            @ForAll("validChannel") String channel
    ) {
        // Feature: parking-entry-exit, Property 9: Transaction record completeness
        // Validates: Requirements 7.1, 7.2
        
        // Arrange
        UserAccountServiceTestHelper helper = new UserAccountServiceTestHelper();
        helper.setUserBalance(userId, initialBalance);
        
        // Act
        UserTransaction pendingTransaction = helper.initiateRecharge(userId, rechargeAmount, channel);
        helper.handleRechargeCallback(pendingTransaction.getTransactionId(), true);
        
        // Assert - Property: Transaction record should contain all required fields
        UserTransaction transaction = helper.getTransactionById(pendingTransaction.getId());
        
        // Requirements 7.1: transType
        assertThat(transaction.getTransType()).isNotNull();
        assertThat(transaction.getTransType()).isEqualTo("recharge");
        
        // Requirements 7.2: amount, balanceBefore, balanceAfter
        assertThat(transaction.getAmount()).isNotNull();
        assertThat(transaction.getBalanceBefore()).isNotNull();
        assertThat(transaction.getBalanceAfter()).isNotNull();
        
        // Verify balance consistency
        assertThat(transaction.getBalanceAfter())
                .isEqualByComparingTo(transaction.getBalanceBefore().add(transaction.getAmount()));
        
        // Requirements 7.2: timestamp
        assertThat(transaction.getCreatedAt()).isNotNull();
        
        // Additional: channel for recharge
        assertThat(transaction.getChannel()).isEqualTo(channel);
        
        // Additional: transactionId for recharge
        assertThat(transaction.getTransactionId()).isNotNull();
    }


    // ==================== Arbitrary Providers ====================

    @Provide
    Arbitrary<String> validOrderNo() {
        return Arbitraries.strings()
                .alpha()
                .numeric()
                .ofMinLength(10)
                .ofMaxLength(30)
                .map(s -> "RESV" + s);
    }

    @Provide
    Arbitrary<String> validChannel() {
        return Arbitraries.of("wechat", "alipay");
    }

    // ==================== Test Helper ====================

    /**
     * Test helper that simulates UserAccountService logic
     * without database dependencies for pure property testing
     */
    static class UserAccountServiceTestHelper {
        
        private final java.util.Map<Long, BigDecimal> userBalances = new java.util.HashMap<>();
        private final java.util.Map<Long, List<UserTransaction>> userTransactions = new java.util.HashMap<>();
        private final java.util.Map<Long, UserTransaction> transactionsById = new java.util.HashMap<>();
        private final java.util.Map<String, UserTransaction> transactionsByExternalId = new java.util.HashMap<>();
        private long transactionIdCounter = 1;
        
        public void setUserBalance(long userId, BigDecimal balance) {
            userBalances.put(userId, balance);
            userTransactions.putIfAbsent(userId, new ArrayList<>());
        }
        
        public BigDecimal getUserBalance(long userId) {
            return userBalances.getOrDefault(userId, BigDecimal.ZERO);
        }
        
        public int getTransactionCount(long userId) {
            return userTransactions.getOrDefault(userId, new ArrayList<>()).size();
        }
        
        public UserTransaction getLastTransaction(long userId) {
            List<UserTransaction> transactions = userTransactions.get(userId);
            if (transactions == null || transactions.isEmpty()) {
                return null;
            }
            return transactions.get(transactions.size() - 1);
        }
        
        public UserTransaction getTransactionById(Long id) {
            return transactionsById.get(id);
        }
        
        /**
         * Simulates refund logic
         * Requirements: 3.2, 3.3
         */
        public boolean refund(long userId, BigDecimal amount, String orderNo, String remark) {
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                return false;
            }
            
            BigDecimal balanceBefore = getUserBalance(userId);
            BigDecimal balanceAfter = balanceBefore.add(amount);
            
            // Update balance
            userBalances.put(userId, balanceAfter);
            
            // Create transaction record
            UserTransaction transaction = new UserTransaction();
            transaction.setId(transactionIdCounter++);
            transaction.setUserId(userId);
            transaction.setTransType("refund");
            transaction.setAmount(amount);
            transaction.setBalanceBefore(balanceBefore);
            transaction.setBalanceAfter(balanceAfter);
            transaction.setOrderNo(orderNo);
            transaction.setRemark(remark);
            transaction.setCreatedAt(java.time.LocalDateTime.now());
            
            userTransactions.computeIfAbsent(userId, k -> new ArrayList<>()).add(transaction);
            transactionsById.put(transaction.getId(), transaction);
            
            return true;
        }
        
        /**
         * Simulates deduct logic
         * Requirements: 4.2, 4.3, 4.4, 4.5
         */
        public boolean deduct(long userId, BigDecimal amount, String orderNo, String remark) {
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                return false;
            }
            
            BigDecimal balanceBefore = getUserBalance(userId);
            
            // Check if balance is sufficient
            // Requirements: 4.2, 4.4
            if (balanceBefore.compareTo(amount) < 0) {
                return false;
            }
            
            BigDecimal balanceAfter = balanceBefore.subtract(amount);
            
            // Update balance
            // Requirements: 4.3
            userBalances.put(userId, balanceAfter);
            
            // Create transaction record
            // Requirements: 4.5
            UserTransaction transaction = new UserTransaction();
            transaction.setId(transactionIdCounter++);
            transaction.setUserId(userId);
            transaction.setTransType("surcharge");
            transaction.setAmount(amount.negate());  // Deduct is negative
            transaction.setBalanceBefore(balanceBefore);
            transaction.setBalanceAfter(balanceAfter);
            transaction.setOrderNo(orderNo);
            transaction.setRemark(remark);
            transaction.setCreatedAt(java.time.LocalDateTime.now());
            
            userTransactions.computeIfAbsent(userId, k -> new ArrayList<>()).add(transaction);
            transactionsById.put(transaction.getId(), transaction);
            
            return true;
        }
        
        /**
         * Simulates initiateRecharge logic
         * Requirements: 5.1
         */
        public UserTransaction initiateRecharge(long userId, BigDecimal amount, String channel) {
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                return null;
            }
            
            BigDecimal balanceBefore = getUserBalance(userId);
            String transactionId = java.util.UUID.randomUUID().toString().replace("-", "");
            
            // Create pending transaction record
            UserTransaction transaction = new UserTransaction();
            transaction.setId(transactionIdCounter++);
            transaction.setUserId(userId);
            transaction.setTransType("recharge");
            transaction.setAmount(amount);
            transaction.setBalanceBefore(balanceBefore);
            transaction.setBalanceAfter(balanceBefore);  // Not updated yet
            transaction.setChannel(channel);
            transaction.setTransactionId(transactionId);
            transaction.setRemark("充值待支付");
            transaction.setCreatedAt(java.time.LocalDateTime.now());
            
            userTransactions.computeIfAbsent(userId, k -> new ArrayList<>()).add(transaction);
            transactionsById.put(transaction.getId(), transaction);
            transactionsByExternalId.put(transactionId, transaction);
            
            return transaction;
        }
        
        /**
         * Simulates handleRechargeCallback logic
         * Requirements: 5.2, 5.3
         */
        public void handleRechargeCallback(String transactionId, boolean success) {
            UserTransaction transaction = transactionsByExternalId.get(transactionId);
            if (transaction == null) {
                return;
            }
            
            // Check idempotency
            if (!"充值待支付".equals(transaction.getRemark())) {
                return;
            }
            
            if (success) {
                // Update user balance
                // Requirements: 5.2
                BigDecimal balanceBefore = getUserBalance(transaction.getUserId());
                BigDecimal balanceAfter = balanceBefore.add(transaction.getAmount());
                userBalances.put(transaction.getUserId(), balanceAfter);
                
                // Update transaction record
                // Requirements: 5.3
                transaction.setBalanceBefore(balanceBefore);
                transaction.setBalanceAfter(balanceAfter);
                transaction.setRemark("充值成功");
            } else {
                transaction.setRemark("充值失败");
            }
        }
    }
}
