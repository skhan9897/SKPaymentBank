package com.bank.skpaymentbank.repository;

import com.bank.skpaymentbank.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {
    Optional<Wallet> findByCustomerId(Long customerId);
    Optional<Wallet> findByWalletNumber(String walletNumber);
}
