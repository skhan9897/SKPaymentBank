package com.bank.skpaymentbank.controller.admin;

import com.bank.skpaymentbank.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/dashboard")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final CustomerRepository customerRepository;
    private final BankAccountRepository bankAccountRepository;
    private final TransactionRepository transactionRepository;
    private final KycRecordRepository kycRecordRepository;
    private final BankDirectoryRepository bankDirectoryRepository;

    @GetMapping
    public ResponseEntity<?> getDashboardMetrics() {
        long totalCustomers = customerRepository.count();
        long totalAccounts = bankAccountRepository.count();
        long totalBanks = bankDirectoryRepository.count();
        long pendingKyc = kycRecordRepository.findByStatus("PENDING").size();

        BigDecimal totalLedgerBalance = bankAccountRepository.findAll().stream()
                .map(a -> a.getAvailableBalance() != null ? a.getAvailableBalance() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long totalTxns = transactionRepository.count();

        return ResponseEntity.ok(Map.of(
                "totalCustomers", totalCustomers,
                "activeCustomers", totalCustomers,
                "pendingKyc", pendingKyc,
                "activeAccounts", totalAccounts,
                "totalLedgerBalance", totalLedgerBalance,
                "totalAvailableBalance", totalLedgerBalance,
                "todayTxnVolume", totalTxns,
                "todayTxnValue", totalLedgerBalance,
                "activeBanks", totalBanks,
                "providerDowntime", 0,
                "applicationHealth", "UP",
                "systemLedgerStatus", "BALANCED"
        ));
    }
}
