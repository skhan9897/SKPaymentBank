package com.bank.skpaymentbank.repository;

import com.bank.skpaymentbank.entity.AdminAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdminAuditLogRepository extends JpaRepository<AdminAuditLog, Long> {
    List<AdminAuditLog> findAllByOrderByCreatedAtDesc();
    List<AdminAuditLog> findByModuleOrderByCreatedAtDesc(String module);
    List<AdminAuditLog> findByAdminUsernameOrderByCreatedAtDesc(String adminUsername);
}
