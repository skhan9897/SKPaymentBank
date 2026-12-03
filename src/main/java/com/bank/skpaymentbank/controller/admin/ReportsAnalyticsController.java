package com.bank.skpaymentbank.controller.admin;

import com.bank.skpaymentbank.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/reports")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class ReportsAnalyticsController {

    private final CustomerRepository customerRepository;
    private final BankAccountRepository bankAccountRepository;
    private final TransactionRepository transactionRepository;
    private final LoanRepository loanRepository;
    private final FixedDepositRepository fixedDepositRepository;

    @GetMapping("/summary")
    public ResponseEntity<?> getReportSummary() {
        long custCount = customerRepository.count();
        long accCount = bankAccountRepository.count();
        long txCount = transactionRepository.count();
        long loanCount = loanRepository.count();
        long fdCount = fixedDepositRepository.count();

        return ResponseEntity.ok(Map.of(
                "totalCustomers", custCount,
                "totalAccounts", accCount,
                "totalTransactions", txCount,
                "totalLoans", loanCount,
                "totalFixedDeposits", fdCount,
                "systemStatus", "OPERATIONAL"
        ));
    }

    @GetMapping("/export/csv")
    public ResponseEntity<byte[]> exportTransactionCsv() {
        String csv = "TxnRef,Type,Amount,Status,Date\n" +
                     "TXN10009823,WELCOME_CREDIT,5000.00,SUCCESS,2026-12-03\n";

        byte[] bytes = csv.getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Banking_Transaction_Report.csv")
                .contentType(MediaType.TEXT_PLAIN)
                .body(bytes);
    }
}
