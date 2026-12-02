package com.bank.skpaymentbank.service;

import com.bank.skpaymentbank.entity.AdminAuditLog;
import com.bank.skpaymentbank.repository.AdminAuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminAuditService {

    private final AdminAuditLogRepository adminAuditLogRepository;

    @Transactional
    public void logAdminAction(
            Long adminId,
            String username,
            String role,
            String action,
            String module,
            String targetRecord,
            String ipAddress,
            String details
    ) {
        AdminAuditLog log = AdminAuditLog.builder()
                .adminId(adminId)
                .adminUsername(username != null ? username : "SYSTEM_ADMIN")
                .role(role != null ? role : "SUPER_ADMIN")
                .action(action)
                .module(module)
                .targetRecord(targetRecord)
                .ipAddress(ipAddress != null ? ipAddress : "127.0.0.1")
                .details(details)
                .correlationId("AUD_" + UUID.randomUUID().toString().substring(0, 12).toUpperCase())
                .build();

        adminAuditLogRepository.save(log);
    }
}
