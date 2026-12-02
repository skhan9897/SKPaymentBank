package com.bank.skpaymentbank.controller;

import com.bank.skpaymentbank.entity.Wallet;
import com.bank.skpaymentbank.repository.CustomerRepository;
import com.bank.skpaymentbank.repository.WalletRepository;
import com.bank.skpaymentbank.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

@RestController
@RequestMapping("/api/v1/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletRepository walletRepository;
    private final CustomerRepository customerRepository;

    @GetMapping("/me")
    public ResponseEntity<?> getMyWallet(@AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));

        Optional<Wallet> walletOpt = walletRepository.findByCustomerId(userDetails.getId());
        if (walletOpt.isPresent()) {
            return ResponseEntity.ok(walletOpt.get());
        }

        var customer = customerRepository.findById(userDetails.getId()).orElseThrow();
        String walletNum = "WAL" + (1000000000L + new Random().nextLong(8999999999L));
        Wallet newWallet = Wallet.builder()
                .customer(customer)
                .walletNumber(walletNum)
                .balance(new BigDecimal("250.00")) // Initial welcome promo bonus
                .kycStatus("MIN_KYC")
                .status("ACTIVE")
                .build();

        newWallet = walletRepository.save(newWallet);
        return ResponseEntity.ok(newWallet);
    }
}
