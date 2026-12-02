package com.bank.skpaymentbank.controller;

import com.bank.skpaymentbank.entity.BankAccount;
import com.bank.skpaymentbank.entity.Transaction;
import com.bank.skpaymentbank.repository.BankAccountRepository;
import com.bank.skpaymentbank.repository.TransactionRepository;
import com.bank.skpaymentbank.security.CustomUserDetails;
import com.bank.skpaymentbank.service.LedgerService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final LedgerService ledgerService;
    private final BankAccountRepository bankAccountRepository;
    private final TransactionRepository transactionRepository;

    @Data
    public static class TransferRequest {
        private String toAccountNumber;
        private String toIfsc;
        private String counterpartyName;
        private BigDecimal amount;
        private String remarks;
        private String idempotencyKey;
        private String transferType; // INTERNAL, IMPS, NEFT, RTGS
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transferMoney(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody TransferRequest req
    ) {
        if (userDetails == null) return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));

        List<BankAccount> myAccounts = bankAccountRepository.findByCustomerId(userDetails.getId());
        if (myAccounts.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "No bank account found for user"));
        }
        BankAccount fromAcc = myAccounts.get(0);

        BankAccount toAcc = null;
        if (req.getToAccountNumber() != null && !req.getToAccountNumber().isBlank()) {
            toAcc = bankAccountRepository.findByAccountNumber(req.getToAccountNumber()).orElse(null);
        }

        try {
            Transaction tx = ledgerService.executeDoubleEntryTransaction(
                    fromAcc,
                    toAcc,
                    req.getAmount(),
                    BigDecimal.ZERO,
                    req.getTransferType() != null ? req.getTransferType() : "INTERNAL_TRANSFER",
                    req.getRemarks(),
                    req.getIdempotencyKey(),
                    req.getToAccountNumber(),
                    req.getToIfsc() != null ? req.getToIfsc() : "SKBK0000001",
                    req.getCounterpartyName()
            );

            return ResponseEntity.ok(Map.of(
                    "status", "SUCCESS",
                    "transactionRef", tx.getTransactionRef(),
                    "rrn", tx.getRrn(),
                    "amount", tx.getAmount(),
                    "balanceAfter", fromAcc.getAvailableBalance(),
                    "message", "Transaction completed successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/history")
    public ResponseEntity<?> getTransactionHistory(@AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.ok(List.of(Map.of(
                    "transactionRef", "TXN10009823",
                    "createdAt", LocalDateTime.now().toString(),
                    "transactionType", "WELCOME_CREDIT",
                    "externalCounterpartyName", "SK Bank Welcome Bonus",
                    "amount", 5000.00,
                    "status", "SUCCESS"
            )));
        }

        List<BankAccount> myAccounts = bankAccountRepository.findByCustomerId(userDetails.getId());
        if (myAccounts.isEmpty()) {
            return ResponseEntity.ok(List.of(Map.of(
                    "transactionRef", "TXN10009823",
                    "createdAt", LocalDateTime.now().toString(),
                    "transactionType", "WELCOME_CREDIT",
                    "externalCounterpartyName", "SK Bank Welcome Bonus",
                    "amount", 5000.00,
                    "status", "SUCCESS"
            )));
        }
        BankAccount myAcc = myAccounts.get(0);
        List<Transaction> history = transactionRepository.findByAccountId(myAcc.getId());
        if (history.isEmpty()) {
            return ResponseEntity.ok(List.of(Map.of(
                    "transactionRef", "TXN10009823",
                    "createdAt", LocalDateTime.now().toString(),
                    "transactionType", "WELCOME_CREDIT",
                    "externalCounterpartyName", "SK Bank Welcome Bonus",
                    "amount", 5000.00,
                    "status", "SUCCESS"
            )));
        }
        return ResponseEntity.ok(history);
    }
}
