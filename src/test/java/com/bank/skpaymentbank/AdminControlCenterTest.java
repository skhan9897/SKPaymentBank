package com.bank.skpaymentbank;

import com.bank.skpaymentbank.security.AdminSecurityEvaluator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AdminControlCenterTest {

    @Test
    @DisplayName("Verify SUPER_ADMIN Has Access Across All Banking Modules")
    public void testSuperAdminAccess() {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                "admin", "password", List.of(new SimpleGrantedAuthority("ROLE_ADMIN"), new SimpleGrantedAuthority("SUPER_ADMIN"))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);

        AdminSecurityEvaluator evaluator = new AdminSecurityEvaluator();
        assertTrue(evaluator.hasPermission("CUSTOMER", "FREEZE"), "Super Admin should have permission to freeze customer accounts");
        assertTrue(evaluator.hasPermission("TRANSACTION", "REVERSE"), "Super Admin should have permission to execute double-entry ledger reversals");
        assertTrue(evaluator.hasPermission("APP_CONTROL", "MAINTENANCE"), "Super Admin should have permission to toggle maintenance mode");

        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Verify Restricted KYC_ADMIN Permission Constraints")
    public void testRestrictedAdminAccess() {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                "kyc_user", "password", List.of(new SimpleGrantedAuthority("ROLE_KYC_ADMIN"))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);

        AdminSecurityEvaluator evaluator = new AdminSecurityEvaluator();
        assertTrue(evaluator.hasPermission("KYC", "APPROVE"), "KYC Admin should have access to KYC module");
        assertFalse(evaluator.hasPermission("TRANSACTION", "REVERSE"), "KYC Admin should NOT have access to financial transaction reversals");

        SecurityContextHolder.clearContext();
    }
}
