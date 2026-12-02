package com.bank.skpaymentbank.repository;

import com.bank.skpaymentbank.entity.AdminPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AdminPermissionRepository extends JpaRepository<AdminPermission, Long> {
    Optional<AdminPermission> findByModuleAndAction(String module, String action);
    List<AdminPermission> findByModule(String module);
}
