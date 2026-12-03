package com.bank.skpaymentbank.controller;

import com.bank.skpaymentbank.entity.BankAccount;
import com.bank.skpaymentbank.entity.BillPayment;
import com.bank.skpaymentbank.repository.BankAccountRepository;
import com.bank.skpaymentbank.repository.BillPaymentRepository;
import com.bank.skpaymentbank.repository.CustomerRepository;
import com.bank.skpaymentbank.security.CustomUserDetails;
import com.bank.skpaymentbank.service.LedgerService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bills")
@RequiredArgsConstructor
public class BillPayController {

    private final BillPaymentRepository billPaymentRepository;
    private final BankAccountRepository bankAccountRepository;
    private final CustomerRepository customerRepository;
    private final LedgerService ledgerService;

    @Data
    public static class BillPayRequest {
        private String billerCategory;
        private String billerName;
        private String consumerNumber;
        private BigDecimal amount;
    }

    @PostMapping("/pay")
    public ResponseEntity<?> payBill(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody BillPayRequest req
    ) {
        if (userDetails == null) return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));

        List<BankAccount> accounts = bankAccountRepository.findByCustomerId(userDetails.getId());
        if (accounts.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "No bank account found"));
        }
        BankAccount fromAcc = accounts.get(0);

        try {
            ledgerService.executeDoubleEntryTransaction(
                    fromAcc,
                    null,
                    req.getAmount(),
                    BigDecimal.ZERO,
                    "BILL_PAY",
                    req.getBillerCategory() + " - " + req.getBillerName(),
                    UUID.randomUUID().toString(),
                    req.getConsumerNumber(),
                    "BBPS",
                    req.getBillerName()
            );

            var customer = customerRepository.findById(userDetails.getId()).orElseThrow();
            String bbpsRef = "BBPS" + System.currentTimeMillis();
            BillPayment bp = BillPayment.builder()
                    .customer(customer)
                    .account(fromAcc)
                    .billerType(req.getBillerCategory() != null ? req.getBillerCategory() : "UTILITY")
                    .consumerNumber(req.getConsumerNumber() != null ? req.getConsumerNumber() : "10002000")
                    .amount(req.getAmount())
                    .transactionRef(bbpsRef)
                    .status("SUCCESS")
                    .build();

            billPaymentRepository.save(bp);

            return ResponseEntity.ok(Map.of(
                    "status", "SUCCESS",
                    "bbpsReferenceNumber", bbpsRef,
                    "amount", req.getAmount(),
                    "billerName", req.getBillerName() != null ? req.getBillerName() : "Utility Provider",
                    "message", "Bill payment processed successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/history")
    public ResponseEntity<?> getBillHistory(@AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        List<BillPayment> history = billPaymentRepository.findByCustomerId(userDetails.getId());
        return ResponseEntity.ok(history);
    }
}
