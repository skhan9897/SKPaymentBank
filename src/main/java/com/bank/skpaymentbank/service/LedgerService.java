package com.bank.skpaymentbank.service;

import com.bank.skpaymentbank.entity.BankAccount;
import com.bank.skpaymentbank.entity.LedgerEntry;
import com.bank.skpaymentbank.entity.Transaction;
import com.bank.skpaymentbank.repository.BankAccountRepository;
import com.bank.skpaymentbank.repository.LedgerEntryRepository;
import com.bank.skpaymentbank.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LedgerService {

    private final BankAccountRepository bankAccountRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final TransactionRepository transactionRepository;

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Transaction executeDoubleEntryTransaction(
            BankAccount fromAccount,
            BankAccount toAccount,
            BigDecimal amount,
            BigDecimal charge,
            String transactionType,
            String remarks,
            String idempotencyKey,
            String externalAccountNumber,
            String externalIfsc,
            String externalCounterpartyName
    ) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transaction amount must be strictly greater than zero");
        }

        // Idempotency Check
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existingTx = transactionRepository.findByIdempotencyKey(idempotencyKey);
            if (existingTx.isPresent()) {
                return existingTx.get();
            }
        }

        String transactionRef = "TXN" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        BigDecimal totalDebit = amount.add(charge != null ? charge : BigDecimal.ZERO);

        // Validate From Account if applicable
        if (fromAccount != null) {
            if (!"ACTIVE".equalsIgnoreCase(fromAccount.getStatus())) {
                throw new IllegalStateException("Source account " + fromAccount.getAccountNumber() + " is not ACTIVE");
            }
            if (fromAccount.getAvailableBalance().compareTo(totalDebit) < 0) {
                throw new IllegalStateException("Insufficient funds in account " + fromAccount.getAccountNumber());
            }

            // Debit From Account
            BigDecimal newFromBalance = fromAccount.getAvailableBalance().subtract(totalDebit);
            fromAccount.setAvailableBalance(newFromBalance);
            fromAccount.setLedgerBalance(newFromBalance);
            bankAccountRepository.save(fromAccount);

            ledgerEntryRepository.save(LedgerEntry.builder()
                    .transactionRef(transactionRef)
                    .account(fromAccount)
                    .entryType("DEBIT")
                    .amount(totalDebit)
                    .balanceAfter(newFromBalance)
                    .description("Transfer Out: " + (toAccount != null ? toAccount.getAccountNumber() : externalCounterpartyName))
                    .build());
        }

        // Validate To Account if internal
        if (toAccount != null) {
            if (!"ACTIVE".equalsIgnoreCase(toAccount.getStatus())) {
                throw new IllegalStateException("Destination account " + toAccount.getAccountNumber() + " is not ACTIVE");
            }

            // Credit To Account
            BigDecimal newToBalance = toAccount.getAvailableBalance().add(amount);
            toAccount.setAvailableBalance(newToBalance);
            toAccount.setLedgerBalance(newToBalance);
            bankAccountRepository.save(toAccount);

            ledgerEntryRepository.save(LedgerEntry.builder()
                    .transactionRef(transactionRef)
                    .account(toAccount)
                    .entryType("CREDIT")
                    .amount(amount)
                    .balanceAfter(newToBalance)
                    .description("Transfer In from: " + (fromAccount != null ? fromAccount.getAccountNumber() : "External Deposit"))
                    .build());
        }

        // Create Master Transaction Record
        Transaction masterTx = Transaction.builder()
                .transactionRef(transactionRef)
                .idempotencyKey(idempotencyKey)
                .fromAccount(fromAccount)
                .toAccount(toAccount)
                .externalAccountNumber(externalAccountNumber)
                .externalIfsc(externalIfsc)
                .externalCounterpartyName(externalCounterpartyName)
                .transactionType(transactionType)
                .amount(amount)
                .charge(charge != null ? charge : BigDecimal.ZERO)
                .status("SUCCESS")
                .remarks(remarks)
                .rrn("RRN" + System.currentTimeMillis())
                .build();

        return transactionRepository.save(masterTx);
    }
}
