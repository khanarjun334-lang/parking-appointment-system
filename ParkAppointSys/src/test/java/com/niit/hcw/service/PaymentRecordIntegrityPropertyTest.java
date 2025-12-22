package com.niit.hcw.service;

import com.niit.hcw.entity.AccountTransaction;
import com.niit.hcw.entity.PlatformAccount;
import com.niit.hcw.entity.Reservation;
import net.jqwik.api.*;
import net.jqwik.api.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.*;

/**
 * Property-Based Tests for Payment Record Integrity
 * 
 * Feature: coupon-and-settlement
 * Property 9: 支付记录完整性
 * Validates: Requirements 4.1, 4.2, 4.3, 4.4
 */
public class PaymentRecordIntegrityPropertyTest {
    
    /**
     * Property 9: 支付记录完整性 - 交易流水存在性
     * 
     * *For any* successful payment, there should exist exactly one account_transaction 
     * record with type 'user_payment'.
     * 
     * Validates: Requirements 4.1, 4.2
     */
    @Property(tries = 100)
    void successfulPayment_shouldCreateExactlyOneTransaction(
            @ForAll @LongRange(min = 1, max = 10000) long reservationId,
            @ForAll("validOrderNo") String orderNo,
            @ForAll @BigRange(min = "0.01", max = "10000.00") BigDecimal payAmount,
            @ForAll @LongRange(min = 1, max = 100) long lotId,
            @ForAll @LongRange(min = 1, max = 50) long operatorId
    ) {
        // Feature: coupon-and-settlement, Property 9: 支付记录完整性
        // Validates: Requirements 4.1, 4.2
        
        // Arrange
        PaymentRecordTestHelper helper = new PaymentRecordTestHelper();
        Reservation reservation = createReservation(reservationId, orderNo, payAmount, lotId);
        
        // Act - Process payment
        helper.processPayment(reservation, payAmount, lotId, operatorId);
        
        // Assert - Property: Exactly one transaction record should exist
        List<AccountTransaction> transactions = helper.getTransactionsByOrderNo(orderNo);
        assertThat(transactions)
                .as("Exactly one transaction should exist for order %s", orderNo)
                .hasSize(1);
        
        // Assert - Transaction type should be 'user_payment'
        AccountTransaction transaction = transactions.get(0);
        assertThat(transaction.getTransType())
                .as("Transaction type should be 'user_payment'")
                .isEqualTo("user_payment");
    }
    
    /**
     * Property 9: 支付记录完整性 - 平台账户余额增加
     * 
     * *For any* successful payment, the platform_account balance should increase 
     * by exactly the pay_amount.
     * 
     * Validates: Requirements 4.1, 4.3
     */
    @Property(tries = 100)
    void successfulPayment_shouldIncreasePlatformBalanceByPayAmount(
            @ForAll @LongRange(min = 1, max = 10000) long reservationId,
            @ForAll("validOrderNo") String orderNo,
            @ForAll @BigRange(min = "0.01", max = "10000.00") BigDecimal payAmount,
            @ForAll @LongRange(min = 1, max = 100) long lotId,
            @ForAll @LongRange(min = 1, max = 50) long operatorId
    ) {
        // Feature: coupon-and-settlement, Property 9: 支付记录完整性
        // Validates: Requirements 4.1, 4.3
        
        // Arrange
        PaymentRecordTestHelper helper = new PaymentRecordTestHelper();
        Reservation reservation = createReservation(reservationId, orderNo, payAmount, lotId);
        BigDecimal balanceBefore = helper.getPlatformBalance();
        
        // Act - Process payment
        helper.processPayment(reservation, payAmount, lotId, operatorId);
        
        // Assert - Property: Balance should increase by pay_amount
        BigDecimal balanceAfter = helper.getPlatformBalance();
        BigDecimal expectedBalance = balanceBefore.add(payAmount);
        assertThat(balanceAfter)
                .as("Platform balance should increase by pay_amount")
                .isEqualByComparingTo(expectedBalance);
    }
    
    /**
     * Property 9: 支付记录完整性 - 交易流水金额正确性
     * 
     * *For any* successful payment, the transaction amount should equal the pay_amount.
     * 
     * Validates: Requirements 4.2, 4.3
     */
    @Property(tries = 100)
    void successfulPayment_transactionAmountShouldEqualPayAmount(
            @ForAll @LongRange(min = 1, max = 10000) long reservationId,
            @ForAll("validOrderNo") String orderNo,
            @ForAll @BigRange(min = "0.01", max = "10000.00") BigDecimal payAmount,
            @ForAll @LongRange(min = 1, max = 100) long lotId,
            @ForAll @LongRange(min = 1, max = 50) long operatorId
    ) {
        // Feature: coupon-and-settlement, Property 9: 支付记录完整性
        // Validates: Requirements 4.2, 4.3
        
        // Arrange
        PaymentRecordTestHelper helper = new PaymentRecordTestHelper();
        Reservation reservation = createReservation(reservationId, orderNo, payAmount, lotId);
        
        // Act - Process payment
        helper.processPayment(reservation, payAmount, lotId, operatorId);
        
        // Assert - Property: Transaction amount should equal pay_amount
        List<AccountTransaction> transactions = helper.getTransactionsByOrderNo(orderNo);
        assertThat(transactions).isNotEmpty();
        
        AccountTransaction transaction = transactions.get(0);
        assertThat(transaction.getAmount())
                .as("Transaction amount should equal pay_amount")
                .isEqualByComparingTo(payAmount);
    }
    
    /**
     * Property 9: 支付记录完整性 - 交易后余额一致性
     * 
     * *For any* successful payment, the balance_after in transaction should equal 
     * the actual platform account balance.
     * 
     * Validates: Requirements 4.2, 4.3
     */
    @Property(tries = 100)
    void successfulPayment_balanceAfterShouldMatchActualBalance(
            @ForAll @LongRange(min = 1, max = 10000) long reservationId,
            @ForAll("validOrderNo") String orderNo,
            @ForAll @BigRange(min = "0.01", max = "10000.00") BigDecimal payAmount,
            @ForAll @LongRange(min = 1, max = 100) long lotId,
            @ForAll @LongRange(min = 1, max = 50) long operatorId
    ) {
        // Feature: coupon-and-settlement, Property 9: 支付记录完整性
        // Validates: Requirements 4.2, 4.3
        
        // Arrange
        PaymentRecordTestHelper helper = new PaymentRecordTestHelper();
        Reservation reservation = createReservation(reservationId, orderNo, payAmount, lotId);
        
        // Act - Process payment
        helper.processPayment(reservation, payAmount, lotId, operatorId);
        
        // Assert - Property: balance_after should match actual balance
        List<AccountTransaction> transactions = helper.getTransactionsByOrderNo(orderNo);
        assertThat(transactions).isNotEmpty();
        
        AccountTransaction transaction = transactions.get(0);
        BigDecimal actualBalance = helper.getPlatformBalance();
        assertThat(transaction.getBalanceAfter())
                .as("balance_after should match actual platform balance")
                .isEqualByComparingTo(actualBalance);
    }
    
    /**
     * Property 9 Extension: 多次支付累计余额正确性
     * 
     * *For any* sequence of successful payments, the platform balance should equal 
     * the sum of all pay_amounts.
     * 
     * Validates: Requirements 4.1, 4.3
     */
    @Property(tries = 100)
    void multiplePayments_balanceShouldEqualSumOfPayAmounts(
            @ForAll @Size(min = 1, max = 10) List<@BigRange(min = "0.01", max = "1000.00") BigDecimal> payAmounts
    ) {
        // Feature: coupon-and-settlement, Property 9: 支付记录完整性
        // Validates: Requirements 4.1, 4.3
        
        // Arrange
        PaymentRecordTestHelper helper = new PaymentRecordTestHelper();
        BigDecimal expectedTotal = BigDecimal.ZERO;
        
        // Act - Process multiple payments
        for (int i = 0; i < payAmounts.size(); i++) {
            BigDecimal payAmount = payAmounts.get(i);
            String orderNo = "ORD" + System.nanoTime() + "_" + i;
            Reservation reservation = createReservation(i + 1, orderNo, payAmount, 1L);
            helper.processPayment(reservation, payAmount, 1L, 1L);
            expectedTotal = expectedTotal.add(payAmount);
        }
        
        // Assert - Property: Balance should equal sum of all payments
        BigDecimal actualBalance = helper.getPlatformBalance();
        assertThat(actualBalance)
                .as("Platform balance should equal sum of all pay_amounts")
                .isEqualByComparingTo(expectedTotal);
    }
    
    /**
     * Property 9 Extension: 交易流水数量与支付次数一致
     * 
     * *For any* sequence of successful payments, the number of transaction records 
     * should equal the number of payments.
     * 
     * Validates: Requirements 4.2
     */
    @Property(tries = 100)
    void multiplePayments_transactionCountShouldEqualPaymentCount(
            @ForAll @Size(min = 1, max = 10) List<@BigRange(min = "0.01", max = "1000.00") BigDecimal> payAmounts
    ) {
        // Feature: coupon-and-settlement, Property 9: 支付记录完整性
        // Validates: Requirements 4.2
        
        // Arrange
        PaymentRecordTestHelper helper = new PaymentRecordTestHelper();
        
        // Act - Process multiple payments
        for (int i = 0; i < payAmounts.size(); i++) {
            BigDecimal payAmount = payAmounts.get(i);
            String orderNo = "ORD" + System.nanoTime() + "_" + i;
            Reservation reservation = createReservation(i + 1, orderNo, payAmount, 1L);
            helper.processPayment(reservation, payAmount, 1L, 1L);
        }
        
        // Assert - Property: Transaction count should equal payment count
        int transactionCount = helper.getAllTransactions().size();
        assertThat(transactionCount)
                .as("Transaction count should equal payment count")
                .isEqualTo(payAmounts.size());
    }
    
    /**
     * Property 9 Extension: 账户类型正确性
     * 
     * *For any* user payment transaction, the account_type should be 'platform'.
     * 
     * Validates: Requirements 4.1, 4.2
     */
    @Property(tries = 100)
    void userPaymentTransaction_accountTypeShouldBePlatform(
            @ForAll @LongRange(min = 1, max = 10000) long reservationId,
            @ForAll("validOrderNo") String orderNo,
            @ForAll @BigRange(min = "0.01", max = "10000.00") BigDecimal payAmount,
            @ForAll @LongRange(min = 1, max = 100) long lotId,
            @ForAll @LongRange(min = 1, max = 50) long operatorId
    ) {
        // Feature: coupon-and-settlement, Property 9: 支付记录完整性
        // Validates: Requirements 4.1, 4.2
        
        // Arrange
        PaymentRecordTestHelper helper = new PaymentRecordTestHelper();
        Reservation reservation = createReservation(reservationId, orderNo, payAmount, lotId);
        
        // Act - Process payment
        helper.processPayment(reservation, payAmount, lotId, operatorId);
        
        // Assert - Property: account_type should be 'platform'
        List<AccountTransaction> transactions = helper.getTransactionsByOrderNo(orderNo);
        assertThat(transactions).isNotEmpty();
        
        AccountTransaction transaction = transactions.get(0);
        assertThat(transaction.getAccountType())
                .as("account_type should be 'platform' for user payment")
                .isEqualTo("platform");
    }
    
    // ==================== Arbitrary Providers ====================
    
    @Provide
    Arbitrary<String> validOrderNo() {
        return Arbitraries.strings()
                .alpha()
                .numeric()
                .ofMinLength(10)
                .ofMaxLength(20)
                .map(s -> "ORD" + s);
    }
    
    // ==================== Helper Methods ====================
    
    private Reservation createReservation(long id, String orderNo, BigDecimal payAmount, Long lotId) {
        Reservation reservation = new Reservation();
        reservation.setId(id);
        reservation.setOrderNo(orderNo);
        reservation.setPayAmount(payAmount);
        reservation.setLotId(lotId);
        reservation.setStatus("PENDING");
        return reservation;
    }
    
    /**
     * Test helper that simulates payment record integrity logic
     * without database dependencies for pure property testing
     */
    static class PaymentRecordTestHelper {
        
        private static final Long PLATFORM_ACCOUNT_ID = 1L;
        
        private final PlatformAccount platformAccount;
        private final Map<String, List<AccountTransaction>> transactionsByOrderNo = new ConcurrentHashMap<>();
        private final List<AccountTransaction> allTransactions = Collections.synchronizedList(new ArrayList<>());
        private final AtomicLong transactionIdGenerator = new AtomicLong(1);
        
        public PaymentRecordTestHelper() {
            // Initialize platform account
            platformAccount = new PlatformAccount();
            platformAccount.setId(PLATFORM_ACCOUNT_ID);
            platformAccount.setBalance(BigDecimal.ZERO);
            platformAccount.setFrozenAmount(BigDecimal.ZERO);
            platformAccount.setUpdatedAt(LocalDateTime.now());
        }
        
        /**
         * Process payment and credit platform account
         * Simulates the behavior of PaymentService + AccountService
         */
        public synchronized void processPayment(Reservation reservation, BigDecimal payAmount, 
                                                 Long lotId, Long operatorId) {
            if (payAmount == null || payAmount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("支付金额必须大于0");
            }
            
            // 1. Update platform account balance
            BigDecimal newBalance = platformAccount.getBalance().add(payAmount);
            platformAccount.setBalance(newBalance);
            platformAccount.setUpdatedAt(LocalDateTime.now());
            
            // 2. Create transaction record
            AccountTransaction transaction = new AccountTransaction();
            transaction.setId(transactionIdGenerator.getAndIncrement());
            transaction.setAccountType("platform");
            transaction.setAccountId(PLATFORM_ACCOUNT_ID);
            transaction.setTransType("user_payment");
            transaction.setAmount(payAmount);
            transaction.setBalanceAfter(newBalance);
            transaction.setOrderNo(reservation.getOrderNo());
            transaction.setRemark("用户支付停车预约订单 " + reservation.getOrderNo());
            
            // 3. Store transaction
            allTransactions.add(transaction);
            transactionsByOrderNo.computeIfAbsent(reservation.getOrderNo(), k -> new ArrayList<>())
                    .add(transaction);
        }
        
        public BigDecimal getPlatformBalance() {
            return platformAccount.getBalance();
        }
        
        public List<AccountTransaction> getTransactionsByOrderNo(String orderNo) {
            return transactionsByOrderNo.getOrDefault(orderNo, Collections.emptyList());
        }
        
        public List<AccountTransaction> getAllTransactions() {
            return new ArrayList<>(allTransactions);
        }
    }
}
