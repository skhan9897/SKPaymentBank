package com.bank.skpaymentbank.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component("adminSecurity")
public class AdminSecurityEvaluator {

    public boolean hasPermission(String module, String action) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        // SUPER_ADMIN and ROLE_ADMIN have complete administrative access across all modules
        boolean isSuperAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") ||
                               a.getAuthority().equals("ROLE_SUPER_ADMIN") ||
                               a.getAuthority().equals("SUPER_ADMIN"));

        if (isSuperAdmin) {
            return true;
        }

        // Check module-specific role privileges
        String requiredRole = "ROLE_" + module.toUpperCase() + "_ADMIN";
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equalsIgnoreCase(requiredRole));
    }
}
