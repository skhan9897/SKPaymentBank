package com.bank.skpaymentbank.controller;

import com.bank.skpaymentbank.entity.BankAccount;
import com.bank.skpaymentbank.entity.BankDirectory;
import com.bank.skpaymentbank.entity.Customer;
import com.bank.skpaymentbank.entity.KycRecord;
import com.bank.skpaymentbank.entity.Transaction;
import com.bank.skpaymentbank.repository.*;
import com.bank.skpaymentbank.service.LedgerService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final CustomerRepository customerRepository;
    private final BankAccountRepository bankAccountRepository;
    private final TransactionRepository transactionRepository;
    private final BankDirectoryRepository bankDirectoryRepository;
    private final KycRecordRepository kycRecordRepository;
    private final AdminUserRepository adminUserRepository;
    private final LedgerService ledgerService;

    @Data
    public static class UpdateLimitsRequest {
        private Long customerId;
        private BigDecimal dailyLimit;
        private BigDecimal monthlyLimit;
        private String riskCategory;
    }

    @Data
    public static class KycReviewRequest {
        private Long kycRecordId;
        private String status; // VERIFIED, REJECTED
        private String remarks;
    }

    @GetMapping("/customers")
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.ok(customerRepository.findAll());
    }

    @GetMapping("/debug/accounts")
    public ResponseEntity<?> debugGetAccountDetails() {
        var customers = customerRepository.findAll();
        var bankAccounts = bankAccountRepository.findAll();
        var adminUsers = adminUserRepository.findAll();

        return ResponseEntity.ok(Map.of(
                "totalCustomers", customers.size(),
                "customers", customers.stream().map(c -> Map.of(
                        "id", c.getId(),
                        "customerNumber", c.getCustomerNumber(),
                        "mobile", c.getMobile(),
                        "email", c.getEmail(),
                        "fullName", c.getFullName(),
                        "status", c.getStatus()
                )).toList(),
                "totalBankAccounts", bankAccounts.size(),
                "bankAccounts", bankAccounts.stream().map(a -> Map.of(
                        "id", a.getId(),
                        "accountNumber", a.getAccountNumber(),
                        "ifsc", a.getIfsc(),
                        "type", a.getAccountType(),
                        "balance", a.getAvailableBalance(),
                        "status", a.getStatus()
                )).toList(),
                "totalAdmins", adminUsers.size(),
                "admins", adminUsers.stream().map(u -> Map.of(
                        "username", u.getUsername(),
                        "email", u.getEmail(),
                        "role", u.getRole()
                )).toList()
        ));
    }

    @PostMapping("/freeze-account/{accountNumber}")
    public ResponseEntity<?> freezeAccount(@PathVariable("accountNumber") String accountNumber) {
        var accOpt = bankAccountRepository.findByAccountNumber(accountNumber);
        if (accOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        BankAccount acc = accOpt.get();
        acc.setStatus("FROZEN");
        bankAccountRepository.save(acc);
        return ResponseEntity.ok(Map.of("message", "Account " + accountNumber + " has been FROZEN", "status", "FROZEN"));
    }

    @PostMapping("/unfreeze-account/{accountNumber}")
    public ResponseEntity<?> unfreezeAccount(@PathVariable("accountNumber") String accountNumber) {
        var accOpt = bankAccountRepository.findByAccountNumber(accountNumber);
        if (accOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        BankAccount acc = accOpt.get();
        acc.setStatus("ACTIVE");
        bankAccountRepository.save(acc);
        return ResponseEntity.ok(Map.of("message", "Account " + accountNumber + " has been UNFROZEN", "status", "ACTIVE"));
    }

    @PostMapping("/update-limits")
    public ResponseEntity<?> updateCustomerLimits(@RequestBody UpdateLimitsRequest req) {
        var custOpt = customerRepository.findById(req.getCustomerId());
        if (custOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Customer cust = custOpt.get();
        if (req.getDailyLimit() != null) cust.setDailyTransferLimit(req.getDailyLimit());
        if (req.getMonthlyLimit() != null) cust.setMonthlyTransferLimit(req.getMonthlyLimit());
        if (req.getRiskCategory() != null) cust.setRiskCategory(req.getRiskCategory());

        customerRepository.save(cust);
        return ResponseEntity.ok(Map.of("message", "Customer limits and risk updated successfully", "customer", cust));
    }

    @PostMapping("/kyc/review")
    public ResponseEntity<?> reviewKycRecord(@RequestBody KycReviewRequest req) {
        var kycOpt = kycRecordRepository.findById(req.getKycRecordId());
        if (kycOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        KycRecord kyc = kycOpt.get();
        kyc.setStatus(req.getStatus());
        kyc.setRemarks(req.getRemarks());
        kyc.setVerifiedAt(LocalDateTime.now());
        kycRecordRepository.save(kyc);

        if ("VERIFIED".equalsIgnoreCase(req.getStatus())) {
            Customer c = kyc.getCustomer();
            c.setStatus("ACTIVE");
            customerRepository.save(c);
        }

        return ResponseEntity.ok(Map.of("message", "KYC Record status updated to " + req.getStatus()));
    }

    @GetMapping("/transactions")
    public ResponseEntity<?> getAllTransactions() {
        return ResponseEntity.ok(transactionRepository.findAllByOrderByCreatedAtDesc());
    }

    @PostMapping("/reverse-transaction/{transactionRef}")
    public ResponseEntity<?> reverseTransaction(@PathVariable("transactionRef") String transactionRef) {
        var txOpt = transactionRepository.findByTransactionRef(transactionRef);
        if (txOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Transaction originalTx = txOpt.get();
        if ("REVERSED".equalsIgnoreCase(originalTx.getStatus())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Transaction is already reversed"));
        }

        try {
            // Execute Atomic Double-Entry Ledger Reversal (From target back to source)
            Transaction reversalTx = ledgerService.executeDoubleEntryTransaction(
                    originalTx.getToAccount(),
                    originalTx.getFromAccount(),
                    originalTx.getAmount(),
                    BigDecimal.ZERO,
                    "REVERSAL",
                    "Admin Reversal of " + transactionRef,
                    "REV_" + System.currentTimeMillis(),
                    originalTx.getFromAccount() != null ? originalTx.getFromAccount().getAccountNumber() : "INTERNAL",
                    "SKBK0000001",
                    "System Ledger Reversal"
            );

            originalTx.setStatus("REVERSED");
            transactionRepository.save(originalTx);

            return ResponseEntity.ok(Map.of(
                    "status", "SUCCESS",
                    "message", "Transaction " + transactionRef + " successfully REVERSED",
                    "reversalRef", reversalTx.getTransactionRef()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/banks")
    public ResponseEntity<?> getAllBanks() {
        return ResponseEntity.ok(bankDirectoryRepository.findAll());
    }

    @PostMapping("/banks/toggle/{bankCode}")
    public ResponseEntity<?> toggleBankStatus(@PathVariable("bankCode") String bankCode) {
        var bankOpt = bankDirectoryRepository.findByBankCode(bankCode);
        if (bankOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        BankDirectory bank = bankOpt.get();
        bank.setIsActive(!bank.getIsActive());
        bankDirectoryRepository.save(bank);
        return ResponseEntity.ok(Map.of("bankCode", bankCode, "isActive", bank.getIsActive()));
    }
}
