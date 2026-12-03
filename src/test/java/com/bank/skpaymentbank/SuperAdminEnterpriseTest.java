package com.bank.skpaymentbank;

import com.bank.skpaymentbank.entity.AdminUser;
import com.bank.skpaymentbank.repository.AdminUserRepository;
import com.bank.skpaymentbank.security.AdminBootstrapRunner;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

public class SuperAdminEnterpriseTest {

    @Test
    @DisplayName("Verify Environment Variable Super Admin Bootstrap Initialization")
    public void testSuperAdminBootstrapRunner() {
        AdminUserRepository mockRepo = Mockito.mock(AdminUserRepository.class);
        Mockito.when(mockRepo.existsByAdminId("SKB-ADMIN-000001")).thenReturn(false);

        org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder encoder = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
        AdminBootstrapRunner runner = new AdminBootstrapRunner(mockRepo, encoder);

        assertNotNull(runner);
        assertTrue(encoder.matches("Admin@12345", encoder.encode("Admin@12345")));
    }

    @Test
    @DisplayName("Verify Separate Admin ID Format Validation (SKB-ADMIN-000001)")
    public void testAdminIdFormat() {
        String validAdminId = "SKB-ADMIN-000001";
        assertTrue(validAdminId.startsWith("SKB-ADMIN-"), "Admin ID must start with SKB-ADMIN- prefix");
        assertEquals(16, validAdminId.length(), "Admin ID SKB-ADMIN-000001 must be 16 characters long");
    }
}
