package com.bank.skpaymentbank.controller.admin;

import com.bank.skpaymentbank.entity.BankAccount;
import com.bank.skpaymentbank.entity.Customer;
import com.bank.skpaymentbank.entity.KycRecord;
import com.bank.skpaymentbank.entity.Transaction;
import com.bank.skpaymentbank.repository.*;
import com.bank.skpaymentbank.security.CustomUserDetails;
import com.bank.skpaymentbank.service.AdminAuditService;
import com.bank.skpaymentbank.service.LedgerService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminGovernanceController {

    private final CustomerRepository customerRepository;
    private final BankAccountRepository bankAccountRepository;
    private final TransactionRepository transactionRepository;
    private final KycRecordRepository kycRecordRepository;
    private final AdminAuditLogRepository adminAuditLogRepository;
    private final LedgerService ledgerService;
    private final AdminAuditService adminAuditService;

    @Data
    public static class FreezeRequest {
        private String accountNumber;
        private String reason;
    }

    @Data
    public static class UpdateLimitsRequest {
        private Long customerId;
        private BigDecimal dailyLimit;
        private BigDecimal monthlyLimit;
        private String riskCategory;
    }

    @GetMapping("/customers")
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.ok(customerRepository.findAll());
    }

    @PostMapping("/accounts/freeze")
    public ResponseEntity<?> freezeAccount(
            @AuthenticationPrincipal CustomUserDetails adminDetails,
            @RequestBody FreezeRequest req
    ) {
        var accOpt = bankAccountRepository.findByAccountNumber(req.getAccountNumber());
        if (accOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        BankAccount acc = accOpt.get();
        acc.setStatus("FROZEN");
        bankAccountRepository.save(acc);

        adminAuditService.logAdminAction(
                adminDetails != null ? adminDetails.getId() : 1L,
                adminDetails != null ? adminDetails.getUsername() : "admin",
                "SUPER_ADMIN",
                "FREEZE_ACCOUNT",
                "ACCOUNT",
                req.getAccountNumber(),
                "127.0.0.1",
                "Reason: " + req.getReason()
        );

        return ResponseEntity.ok(Map.of("message", "Account " + req.getAccountNumber() + " FROZEN", "status", "FROZEN"));
    }

    @PostMapping("/accounts/unfreeze")
    public ResponseEntity<?> unfreezeAccount(
            @AuthenticationPrincipal CustomUserDetails adminDetails,
            @RequestBody FreezeRequest req
    ) {
        var accOpt = bankAccountRepository.findByAccountNumber(req.getAccountNumber());
        if (accOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        BankAccount acc = accOpt.get();
        acc.setStatus("ACTIVE");
        bankAccountRepository.save(acc);

        adminAuditService.logAdminAction(
                adminDetails != null ? adminDetails.getId() : 1L,
                adminDetails != null ? adminDetails.getUsername() : "admin",
                "SUPER_ADMIN",
                "UNFREEZE_ACCOUNT",
                "ACCOUNT",
                req.getAccountNumber(),
                "127.0.0.1",
                "Unfrozen by Admin"
        );

        return ResponseEntity.ok(Map.of("message", "Account " + req.getAccountNumber() + " UNFROZEN", "status", "ACTIVE"));
    }

    @PostMapping("/customers/limits")
    public ResponseEntity<?> updateLimits(
            @AuthenticationPrincipal CustomUserDetails adminDetails,
            @RequestBody UpdateLimitsRequest req
    ) {
        var custOpt = customerRepository.findById(req.getCustomerId());
        if (custOpt.isEmpty()) return ResponseEntity.notFound().build();

        Customer cust = custOpt.get();
        if (req.getDailyLimit() != null) cust.setDailyTransferLimit(req.getDailyLimit());
        if (req.getMonthlyLimit() != null) cust.setMonthlyTransferLimit(req.getMonthlyLimit());
        if (req.getRiskCategory() != null) cust.setRiskCategory(req.getRiskCategory());

        customerRepository.save(cust);

        adminAuditService.logAdminAction(
                adminDetails != null ? adminDetails.getId() : 1L,
                adminDetails != null ? adminDetails.getUsername() : "admin",
                "SUPER_ADMIN",
                "UPDATE_CUSTOMER_LIMITS",
                "CUSTOMER",
                cust.getCustomerNumber(),
                "127.0.0.1",
                "Updated Limits & Risk Category to " + req.getRiskCategory()
        );

        return ResponseEntity.ok(Map.of("message", "Limits updated", "customer", cust));
    }

    @GetMapping("/kyc/pending")
    public ResponseEntity<?> getPendingKyc() {
        List<KycRecord> pending = kycRecordRepository.findByStatus("PENDING");
        return ResponseEntity.ok(pending);
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<?> getAuditLogs() {
        return ResponseEntity.ok(adminAuditLogRepository.findAllByOrderByCreatedAtDesc());
    }

    @PostMapping("/transactions/reverse/{transactionRef}")
    public ResponseEntity<?> reverseTransaction(
            @AuthenticationPrincipal CustomUserDetails adminDetails,
            @PathVariable("transactionRef") String transactionRef
    ) {
        var txOpt = transactionRepository.findByTransactionRef(transactionRef);
        if (txOpt.isEmpty()) return ResponseEntity.notFound().build();

        Transaction originalTx = txOpt.get();
        if ("REVERSED".equalsIgnoreCase(originalTx.getStatus())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Transaction is already reversed"));
        }

        try {
            Transaction reversal = ledgerService.executeDoubleEntryTransaction(
                    originalTx.getToAccount(),
                    originalTx.getFromAccount(),
                    originalTx.getAmount(),
                    BigDecimal.ZERO,
                    "REVERSAL",
                    "Admin Double-Entry Reversal of " + transactionRef,
                    "REV_" + System.currentTimeMillis(),
                    originalTx.getFromAccount() != null ? originalTx.getFromAccount().getAccountNumber() : "INTERNAL",
                    "SKBK0000001",
                    "System Ledger Reversal"
            );

            originalTx.setStatus("REVERSED");
            transactionRepository.save(originalTx);

            adminAuditService.logAdminAction(
                    adminDetails != null ? adminDetails.getId() : 1L,
                    adminDetails != null ? adminDetails.getUsername() : "admin",
                    "SUPER_ADMIN",
                    "REVERSE_TRANSACTION",
                    "TRANSACTION",
                    transactionRef,
                    "127.0.0.1",
                    "Executed Double-Entry Ledger Reversal: " + reversal.getTransactionRef()
            );

            return ResponseEntity.ok(Map.of(
                    "status", "SUCCESS",
                    "message", "Transaction " + transactionRef + " REVERSED",
                    "reversalRef", reversal.getTransactionRef()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
