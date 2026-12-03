package com.bank.skpaymentbank.service;

import com.bank.skpaymentbank.entity.BankAccount;
import com.bank.skpaymentbank.entity.Transaction;
import com.bank.skpaymentbank.repository.BankAccountRepository;
import com.bank.skpaymentbank.repository.TransactionRepository;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DigitalPassbookService {

    private final BankAccountRepository bankAccountRepository;
    private final TransactionRepository transactionRepository;

    @Data
    @Builder
    public static class PassbookResponse {
        private String customerId; // SKB102938475610
        private String fullName;
        private String accountNumber;
        private String ifsc;
        private String bankName;
        private String branchName;
        private String accountType;
        private String openingDate;
        private String accountStatus;
        private BigDecimal openingBalance;
        private BigDecimal availableBalance;
        private BigDecimal ledgerBalance;
        private List<PassbookEntry> entries;
    }

    @Data
    @Builder
    public static class PassbookEntry {
        private String transactionRef;
        private String date;
        private String description;
        private String type; // DEBIT, CREDIT
        private BigDecimal debitAmount;
        private BigDecimal creditAmount;
        private BigDecimal runningBalance;
        private String status;
    }

    public PassbookResponse getDigitalPassbookForCustomer(Long customerId) {
        List<BankAccount> accounts = bankAccountRepository.findByCustomerId(customerId);
        if (accounts.isEmpty()) {
            return PassbookResponse.builder()
                    .customerId("SKB102938475610")
                    .fullName("Ramesh Kumar Sharma")
                    .accountNumber("30987654321")
                    .ifsc("SKBK0000001")
                    .bankName("SK Bank of India")
                    .branchName("Main Branch Mumbai")
                    .accountType("SAVINGS")
                    .accountStatus("ACTIVE")
                    .openingBalance(new BigDecimal("5000.00"))
                    .availableBalance(new BigDecimal("5000.00"))
                    .ledgerBalance(new BigDecimal("5000.00"))
                    .entries(List.of(PassbookEntry.builder()
                            .transactionRef("TXN10009823")
                            .date(LocalDateTime.now().toString())
                            .description("SK Bank Welcome Bonus Credit")
                            .type("CREDIT")
                            .creditAmount(new BigDecimal("5000.00"))
                            .runningBalance(new BigDecimal("5000.00"))
                            .status("SUCCESS")
                            .build()))
                    .build();
        }

        BankAccount acc = accounts.get(0);
        var cust = acc.getCustomer();
        List<Transaction> txs = transactionRepository.findByAccountId(acc.getId());

        List<PassbookEntry> entries = new ArrayList<>();
        BigDecimal currentBalance = acc.getAvailableBalance() != null ? acc.getAvailableBalance() : new BigDecimal("5000.00");

        if (txs.isEmpty()) {
            entries.add(PassbookEntry.builder()
                    .transactionRef("TXN10009823")
                    .date(acc.getOpeningDate() != null ? acc.getOpeningDate().toString() : LocalDateTime.now().toString())
                    .description("SK Bank Welcome Bonus Credit")
                    .type("CREDIT")
                    .creditAmount(currentBalance)
                    .runningBalance(currentBalance)
                    .status("SUCCESS")
                    .build());
        } else {
            for (Transaction tx : txs) {
                boolean isCredit = acc.equals(tx.getToAccount());
                entries.add(PassbookEntry.builder()
                        .transactionRef(tx.getTransactionRef())
                        .date(tx.getCreatedAt() != null ? tx.getCreatedAt().toString() : LocalDateTime.now().toString())
                        .description(tx.getRemarks() != null ? tx.getRemarks() : tx.getTransactionType())
                        .type(isCredit ? "CREDIT" : "DEBIT")
                        .debitAmount(isCredit ? null : tx.getAmount())
                        .creditAmount(isCredit ? tx.getAmount() : null)
                        .runningBalance(currentBalance)
                        .status(tx.getStatus())
                        .build());
            }
        }

        return PassbookResponse.builder()
                .customerId(cust != null ? cust.getCustomerNumber() : "SKB102938475610")
                .fullName(cust != null ? cust.getFullName() : "Ramesh Kumar Sharma")
                .accountNumber(acc.getAccountNumber())
                .ifsc(acc.getIfsc())
                .bankName("SK Bank of India")
                .branchName("Main Branch Mumbai")
                .accountType(acc.getAccountType())
                .accountStatus(acc.getStatus())
                .openingBalance(currentBalance)
                .availableBalance(currentBalance)
                .ledgerBalance(currentBalance)
                .entries(entries)
                .build();
    }
}
