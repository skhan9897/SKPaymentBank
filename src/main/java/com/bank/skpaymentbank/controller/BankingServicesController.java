package com.bank.skpaymentbank.controller;

import com.bank.skpaymentbank.entity.*;
import com.bank.skpaymentbank.repository.*;
import com.bank.skpaymentbank.security.CustomUserDetails;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Random;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class BankingServicesController {

    private final CustomerRepository customerRepository;
    private final BankAccountRepository bankAccountRepository;
    private final AtmRequestRepository atmRequestRepository;
    private final ChequeBookRequestRepository chequeBookRequestRepository;
    private final FixedDepositRepository fixedDepositRepository;
    private final LoanRepository loanRepository;

    @Data
    public static class AtmApplyReq {
        private String cardType; // DEBIT_CLASSIC, DEBIT_PLATINUM, DEBIT_RUPAY
    }

    @Data
    public static class ChequeReq {
        private Integer leavesCount; // 25, 50, 100
    }

    @Data
    public static class FdCreateReq {
        private BigDecimal principalAmount;
        private Integer tenureMonths; // e.g. 12
    }

    @Data
    public static class LoanApplyReq {
        private String loanType; // PERSONAL, HOME, EDUCATION, BUSINESS
        private BigDecimal amount;
        private Integer tenureMonths; // e.g. 24
    }

    @PostMapping("/cards/atm-apply")
    public ResponseEntity<?> applyAtmCard(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody AtmApplyReq req
    ) {
        Long custId = userDetails != null ? userDetails.getId() : 1L;
        List<BankAccount> accs = bankAccountRepository.findByCustomerId(custId);
        if (accs.isEmpty()) return ResponseEntity.badRequest().body(Map.of("error", "Bank account not found"));

        Customer cust = customerRepository.findById(custId).orElse(null);
        AtmRequest cardReq = AtmRequest.builder()
                .customer(cust)
                .account(accs.get(0))
                .cardType(req.getCardType() != null ? req.getCardType() : "DEBIT_CLASSIC")
                .status("PENDING")
                .build();

        cardReq = atmRequestRepository.save(cardReq);
        return ResponseEntity.ok(Map.of("message", "ATM Card Application Submitted Successfully", "requestId", cardReq.getId(), "status", "PENDING"));
    }

    @GetMapping("/cards/atm-requests")
    public ResponseEntity<?> getAtmRequests(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Long custId = userDetails != null ? userDetails.getId() : 1L;
        return ResponseEntity.ok(atmRequestRepository.findByCustomerId(custId));
    }

    @PostMapping("/chequebook/request")
    public ResponseEntity<?> requestChequeBook(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody ChequeReq req
    ) {
        Long custId = userDetails != null ? userDetails.getId() : 1L;
        List<BankAccount> accs = bankAccountRepository.findByCustomerId(custId);
        if (accs.isEmpty()) return ResponseEntity.badRequest().body(Map.of("error", "Bank account not found"));

        Customer cust = customerRepository.findById(custId).orElse(null);
        ChequeBookRequest chqReq = ChequeBookRequest.builder()
                .customer(cust)
                .account(accs.get(0))
                .leavesCount(req.getLeavesCount() != null ? req.getLeavesCount() : 25)
                .status("PENDING")
                .build();

        chqReq = chequeBookRequestRepository.save(chqReq);
        return ResponseEntity.ok(Map.of("message", "Cheque Book Request Submitted", "requestId", chqReq.getId(), "status", "PENDING"));
    }

    @GetMapping("/chequebook/my-requests")
    public ResponseEntity<?> getMyChequeBookRequests(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Long custId = userDetails != null ? userDetails.getId() : 1L;
        return ResponseEntity.ok(chequeBookRequestRepository.findByCustomerId(custId));
    }

    @PostMapping("/fd/create")
    public ResponseEntity<?> createFixedDeposit(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody FdCreateReq req
    ) {
        Long custId = userDetails != null ? userDetails.getId() : 1L;
        List<BankAccount> accs = bankAccountRepository.findByCustomerId(custId);
        if (accs.isEmpty()) return ResponseEntity.badRequest().body(Map.of("error", "Bank account not found"));

        BigDecimal principal = req.getPrincipalAmount() != null ? req.getPrincipalAmount() : new BigDecimal("10000.00");
        Integer tenure = req.getTenureMonths() != null ? req.getTenureMonths() : 12;

        // Interest calculation: principal * (1 + 0.075 * tenure / 12)
        BigDecimal interestRate = new BigDecimal("7.50");
        BigDecimal maturity = principal.add(principal.multiply(interestRate).multiply(BigDecimal.valueOf(tenure)).divide(new BigDecimal("1200"), 2, RoundingMode.HALF_UP));

        Customer cust = customerRepository.findById(custId).orElse(null);
        String fdNum = "FD" + (1000000000L + new Random().nextLong(8999999999L));

        FixedDeposit fd = FixedDeposit.builder()
                .customer(cust)
                .account(accs.get(0))
                .fdNumber(fdNum)
                .principalAmount(principal)
                .interestRate(interestRate)
                .tenureMonths(tenure)
                .maturityAmount(maturity)
                .status("ACTIVE")
                .build();

        fd = fixedDepositRepository.save(fd);
        return ResponseEntity.ok(Map.of("message", "Fixed Deposit Created Successfully", "fdNumber", fd.getFdNumber(), "maturityAmount", fd.getMaturityAmount(), "status", "ACTIVE"));
    }

    @GetMapping("/fd/my-fds")
    public ResponseEntity<?> getMyFixedDeposits(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Long custId = userDetails != null ? userDetails.getId() : 1L;
        return ResponseEntity.ok(fixedDepositRepository.findByCustomerId(custId));
    }

    @PostMapping("/loans/apply")
    public ResponseEntity<?> applyForLoan(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody LoanApplyReq req
    ) {
        Long custId = userDetails != null ? userDetails.getId() : 1L;
        List<BankAccount> accs = bankAccountRepository.findByCustomerId(custId);
        if (accs.isEmpty()) return ResponseEntity.badRequest().body(Map.of("error", "Bank account not found"));

        BigDecimal amount = req.getAmount() != null ? req.getAmount() : new BigDecimal("50000.00");
        Integer tenure = req.getTenureMonths() != null ? req.getTenureMonths() : 24;
        BigDecimal emi = amount.divide(BigDecimal.valueOf(tenure), 2, RoundingMode.HALF_UP);

        Customer cust = customerRepository.findById(custId).orElse(null);
        String loanNum = "LN" + (1000000000L + new Random().nextLong(8999999999L));

        Loan loan = Loan.builder()
                .customer(cust)
                .account(accs.get(0))
                .loanNumber(loanNum)
                .loanType(req.getLoanType() != null ? req.getLoanType() : "PERSONAL")
                .amount(amount)
                .emiAmount(emi)
                .tenureMonths(tenure)
                .interestRate(new BigDecimal("10.50"))
                .status("PENDING")
                .build();

        loan = loanRepository.save(loan);
        return ResponseEntity.ok(Map.of("message", "Loan Application Submitted Successfully", "loanNumber", loan.getLoanNumber(), "emiAmount", loan.getEmiAmount(), "status", "PENDING"));
    }

    @GetMapping("/loans/my-loans")
    public ResponseEntity<?> getMyLoans(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Long custId = userDetails != null ? userDetails.getId() : 1L;
        return ResponseEntity.ok(loanRepository.findByCustomerId(custId));
    }
}
