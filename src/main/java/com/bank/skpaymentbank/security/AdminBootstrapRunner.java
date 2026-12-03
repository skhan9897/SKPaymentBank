package com.bank.skpaymentbank.security;

import com.bank.skpaymentbank.entity.AdminUser;
import com.bank.skpaymentbank.repository.AdminUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdminBootstrapRunner implements ApplicationRunner {

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${ADMIN_BOOTSTRAP_ID:SKB-ADMIN-000001}")
    private String bootstrapAdminId;

    @Value("${ADMIN_BOOTSTRAP_SECRET:Admin@12345}")
    private String bootstrapSecret;

    @Override
    public void run(ApplicationArguments args) {
        if (!adminUserRepository.existsByAdminId(bootstrapAdminId)) {
            AdminUser superAdmin = AdminUser.builder()
                    .adminId(bootstrapAdminId)
                    .username("admin")
                    .email("admin@skbank.com")
                    .fullName("SK Bank Root System Administrator")
                    .passwordHash(passwordEncoder.encode(bootstrapSecret))
                    .role("SUPER_ADMIN")
                    .mustChangePassword(false)
                    .status("ACTIVE")
                    .build();

            adminUserRepository.save(superAdmin);
            log.info("Super Admin Bootstrap Initialized for ID: {}", bootstrapAdminId);
        }
    }
}
