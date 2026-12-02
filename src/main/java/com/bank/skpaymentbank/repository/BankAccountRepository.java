package com.bank.skpaymentbank.repository;

import com.bank.skpaymentbank.entity.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {
    Optional<BankAccount> findByAccountNumber(String accountNumber);
    List<BankAccount> findByCustomerId(Long customerId);
    Optional<BankAccount> findByAccountType(String accountType);
    boolean existsByAccountNumber(String accountNumber);
}
