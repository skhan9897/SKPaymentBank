package com.bank.skpaymentbank.controller;

import com.bank.skpaymentbank.entity.BankAccount;
import com.bank.skpaymentbank.repository.BankAccountRepository;
import com.bank.skpaymentbank.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final BankAccountRepository bankAccountRepository;

    @GetMapping("/me")
    public ResponseEntity<?> getMyAccounts(@AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        List<BankAccount> accounts = bankAccountRepository.findByCustomerId(userDetails.getId());
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/summary")
    public ResponseEntity<?> getAccountSummary(@AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        List<BankAccount> accounts = bankAccountRepository.findByCustomerId(userDetails.getId());
        if (accounts.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        BankAccount mainAcc = accounts.get(0);
        return ResponseEntity.ok(Map.of(
                "accountNumber", mainAcc.getAccountNumber(),
                "ifsc", mainAcc.getIfsc(),
                "accountType", mainAcc.getAccountType(),
                "availableBalance", mainAcc.getAvailableBalance(),
                "ledgerBalance", mainAcc.getLedgerBalance(),
                "currency", mainAcc.getCurrency(),
                "status", mainAcc.getStatus(),
                "bankName", "SK Bank of India"
        ));
    }
}
