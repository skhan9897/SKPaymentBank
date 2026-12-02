package com.bank.skpaymentbank.repository;

import com.bank.skpaymentbank.entity.BankDirectory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BankDirectoryRepository extends JpaRepository<BankDirectory, Long> {
    Optional<BankDirectory> findByBankCode(String bankCode);
    Optional<BankDirectory> findByIfscPrefix(String ifscPrefix);
    List<BankDirectory> findByIsActiveTrue();
    List<BankDirectory> findByBankNameContainingIgnoreCase(String query);
}
