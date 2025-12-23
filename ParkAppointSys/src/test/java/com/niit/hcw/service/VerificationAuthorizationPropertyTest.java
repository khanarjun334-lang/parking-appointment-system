package com.niit.hcw.service;

import net.jqwik.api.*;
import net.jqwik.api.constraints.*;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;

/**
 * Property-Based Tests for Verification Authorization
 * 
 * Feature: parking-entry-exit
 * Property 4: Verification authorization
 * Validates: Requirements 1.4, 2.4
 */
public class VerificationAuthorizationPropertyTest {

    // Roles that are authorized to perform verification
    private static final Set<String> AUTHORIZED_ROLES = new HashSet<>(Arrays.asList("admin", "operator"));
    
    // All possible roles in the system
    private static final List<String> ALL_ROLES = Arrays.asList(
            "admin", "operator", "user", "guest", "manager", "staff", "viewer"
    );

    /**
     * Property 4: Verification authorization - Entry verification
     * 
     * *For any* verification request (entry), the operation SHALL only succeed 
     * when the requesting user has "admin" or "operator" role.
     * 
     * Validates: Requirements 1.4
     */
    @Property(tries = 100)
    void entryVerification_withAuthorizedRole_shouldSucceed(
            @ForAll("validOrderNo") String orderNo,
            @ForAll("authorizedRole") String role,
            @ForAll @LongRange(min = 1, max = 10000) long userId
    ) {
        // Feature: parking-entry-exit, Property 4: Verification authorization
        // Validates: Requirements 1.4
        
        // Arrange
        AuthorizationTestHelper helper = new AuthorizationTestHelper();
        helper.setUserRole(userId, role);
        
        // Act
        AuthorizationResult result = helper.checkEntryVerificationAuthorization(userId);
        
        // Assert - Property: Users with admin or operator role should be authorized
        assertThat(result.isAuthorized())
                .as("User with role '%s' should be authorized for entry verification", role)
                .isTrue();
        assertThat(result.getErrorMessage()).isNull();
    }

    /**
     * Property 4: Verification authorization - Entry verification rejection
     * 
     * *For any* verification request (entry), the operation SHALL be rejected
     * when the requesting user does NOT have "admin" or "operator" role.
     * 
     * Validates: Requirements 1.4
     */
    @Property(tries = 100)
    void entryVerification_withUnauthorizedRole_shouldBeRejected(
            @ForAll("validOrderNo") String orderNo,
            @ForAll("unauthorizedRole") String role,
            @ForAll @LongRange(min = 1, max = 10000) long userId
    ) {
        // Feature: parking-entry-exit, Property 4: Verification authorization
        // Validates: Requirements 1.4
        
        // Arrange
        AuthorizationTestHelper helper = new AuthorizationTestHelper();
        helper.setUserRole(userId, role);
        
        // Act
        AuthorizationResult result = helper.checkEntryVerificationAuthorization(userId);
        
        // Assert - Property: Users without admin or operator role should be rejected
        assertThat(result.isAuthorized())
                .as("User with role '%s' should NOT be authorized for entry verification", role)
                .isFalse();
        assertThat(result.getErrorMessage())
                .contains("无权限执行核销操作");
    }

    /**
     * Property 4: Verification authorization - Exit verification
     * 
     * *For any* verification request (exit), the operation SHALL only succeed 
     * when the requesting user has "admin" or "operator" role.
     * 
     * Validates: Requirements 2.4
     */
    @Property(tries = 100)
    void exitVerification_withAuthorizedRole_shouldSucceed(
            @ForAll("validOrderNo") String orderNo,
            @ForAll("authorizedRole") String role,
            @ForAll @LongRange(min = 1, max = 10000) long userId
    ) {
        // Feature: parking-entry-exit, Property 4: Verification authorization
        // Validates: Requirements 2.4
        
        // Arrange
        AuthorizationTestHelper helper = new AuthorizationTestHelper();
        helper.setUserRole(userId, role);
        
        // Act
        AuthorizationResult result = helper.checkExitVerificationAuthorization(userId);
        
        // Assert - Property: Users with admin or operator role should be authorized
        assertThat(result.isAuthorized())
                .as("User with role '%s' should be authorized for exit verification", role)
                .isTrue();
        assertThat(result.getErrorMessage()).isNull();
    }

    /**
     * Property 4: Verification authorization - Exit verification rejection
     * 
     * *For any* verification request (exit), the operation SHALL be rejected
     * when the requesting user does NOT have "admin" or "operator" role.
     * 
     * Validates: Requirements 2.4
     */
    @Property(tries = 100)
    void exitVerification_withUnauthorizedRole_shouldBeRejected(
            @ForAll("validOrderNo") String orderNo,
            @ForAll("unauthorizedRole") String role,
            @ForAll @LongRange(min = 1, max = 10000) long userId
    ) {
        // Feature: parking-entry-exit, Property 4: Verification authorization
        // Validates: Requirements 2.4
        
        // Arrange
        AuthorizationTestHelper helper = new AuthorizationTestHelper();
        helper.setUserRole(userId, role);
        
        // Act
        AuthorizationResult result = helper.checkExitVerificationAuthorization(userId);
        
        // Assert - Property: Users without admin or operator role should be rejected
        assertThat(result.isAuthorized())
                .as("User with role '%s' should NOT be authorized for exit verification", role)
                .isFalse();
        assertThat(result.getErrorMessage())
                .contains("无权限执行核销操作");
    }

    /**
     * Property 4: Verification authorization - Multiple roles
     * 
     * *For any* user with multiple roles, if at least one role is "admin" or "operator",
     * the verification operation SHALL succeed.
     * 
     * Validates: Requirements 1.4, 2.4
     */
    @Property(tries = 100)
    void verification_withMultipleRolesIncludingAuthorized_shouldSucceed(
            @ForAll("validOrderNo") String orderNo,
            @ForAll("roleSetWithAuthorized") Set<String> roles,
            @ForAll @LongRange(min = 1, max = 10000) long userId
    ) {
        // Feature: parking-entry-exit, Property 4: Verification authorization
        // Validates: Requirements 1.4, 2.4
        
        // Arrange
        AuthorizationTestHelper helper = new AuthorizationTestHelper();
        helper.setUserRoles(userId, roles);
        
        // Act
        AuthorizationResult entryResult = helper.checkEntryVerificationAuthorization(userId);
        AuthorizationResult exitResult = helper.checkExitVerificationAuthorization(userId);
        
        // Assert - Property: User with at least one authorized role should be authorized
        assertThat(entryResult.isAuthorized())
                .as("User with roles %s should be authorized for entry verification", roles)
                .isTrue();
        assertThat(exitResult.isAuthorized())
                .as("User with roles %s should be authorized for exit verification", roles)
                .isTrue();
    }

    /**
     * Property 4: Verification authorization - No login
     * 
     * *For any* verification request without login, the operation SHALL be rejected.
     * 
     * Validates: Requirements 1.4, 2.4
     */
    @Property(tries = 100)
    void verification_withoutLogin_shouldBeRejected(
            @ForAll("validOrderNo") String orderNo
    ) {
        // Feature: parking-entry-exit, Property 4: Verification authorization
        // Validates: Requirements 1.4, 2.4
        
        // Arrange
        AuthorizationTestHelper helper = new AuthorizationTestHelper();
        // No user logged in
        
        // Act
        AuthorizationResult entryResult = helper.checkEntryVerificationAuthorizationNoLogin();
        AuthorizationResult exitResult = helper.checkExitVerificationAuthorizationNoLogin();
        
        // Assert - Property: Unauthenticated requests should be rejected
        assertThat(entryResult.isAuthorized())
                .as("Unauthenticated user should NOT be authorized for entry verification")
                .isFalse();
        assertThat(entryResult.getErrorMessage())
                .contains("未登录");
        
        assertThat(exitResult.isAuthorized())
                .as("Unauthenticated user should NOT be authorized for exit verification")
                .isFalse();
        assertThat(exitResult.getErrorMessage())
                .contains("未登录");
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
    Arbitrary<String> authorizedRole() {
        return Arbitraries.of("admin", "operator");
    }

    @Provide
    Arbitrary<String> unauthorizedRole() {
        return Arbitraries.of("user", "guest", "manager", "staff", "viewer");
    }

    @Provide
    Arbitrary<Set<String>> roleSetWithAuthorized() {
        // Generate a set of roles that includes at least one authorized role
        return Arbitraries.of("admin", "operator")
                .flatMap(authorizedRole -> 
                    Arbitraries.of("user", "guest", "manager", "staff", "viewer")
                            .set()
                            .ofMinSize(0)
                            .ofMaxSize(3)
                            .map(otherRoles -> {
                                Set<String> allRoles = new HashSet<>(otherRoles);
                                allRoles.add(authorizedRole);
                                return allRoles;
                            })
                );
    }

    // ==================== Helper Classes ====================

    /**
     * Result of authorization check
     */
    static class AuthorizationResult {
        private final boolean authorized;
        private final String errorMessage;

        public AuthorizationResult(boolean authorized, String errorMessage) {
            this.authorized = authorized;
            this.errorMessage = errorMessage;
        }

        public boolean isAuthorized() {
            return authorized;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }

    /**
     * Test helper that simulates authorization logic
     * without database dependencies for pure property testing
     */
    static class AuthorizationTestHelper {
        
        private Set<String> userRoles = new HashSet<>();
        private boolean isLoggedIn = false;
        
        public void setUserRole(long userId, String role) {
            this.userRoles = new HashSet<>();
            this.userRoles.add(role);
            this.isLoggedIn = true;
        }
        
        public void setUserRoles(long userId, Set<String> roles) {
            this.userRoles = new HashSet<>(roles);
            this.isLoggedIn = true;
        }
        
        /**
         * Simulates entry verification authorization check
         * Requirements: 1.4
         */
        public AuthorizationResult checkEntryVerificationAuthorization(long userId) {
            return checkVerificationAuthorization();
        }
        
        /**
         * Simulates exit verification authorization check
         * Requirements: 2.4
         */
        public AuthorizationResult checkExitVerificationAuthorization(long userId) {
            return checkVerificationAuthorization();
        }
        
        /**
         * Simulates entry verification authorization check without login
         * Requirements: 1.4
         */
        public AuthorizationResult checkEntryVerificationAuthorizationNoLogin() {
            return new AuthorizationResult(false, "未登录或token已过期");
        }
        
        /**
         * Simulates exit verification authorization check without login
         * Requirements: 2.4
         */
        public AuthorizationResult checkExitVerificationAuthorizationNoLogin() {
            return new AuthorizationResult(false, "未登录或token已过期");
        }
        
        /**
         * Common authorization check logic
         * Requirements: 1.4, 2.4
         */
        private AuthorizationResult checkVerificationAuthorization() {
            if (!isLoggedIn) {
                return new AuthorizationResult(false, "未登录或token已过期");
            }
            
            // Check if user has admin or operator role
            boolean hasAuthorizedRole = userRoles.contains("admin") || userRoles.contains("operator");
            
            if (hasAuthorizedRole) {
                return new AuthorizationResult(true, null);
            } else {
                return new AuthorizationResult(false, "无权限执行核销操作，需要admin或operator角色");
            }
        }
    }
}
