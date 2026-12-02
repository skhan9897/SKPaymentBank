package com.bank.skpaymentbank.repository;

import com.bank.skpaymentbank.entity.AdminSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AdminSessionRepository extends JpaRepository<AdminSession, Long> {
    Optional<AdminSession> findByToken(String token);
    List<AdminSession> findByAdminUserIdAndStatus(Long adminUserId, String status);
}
