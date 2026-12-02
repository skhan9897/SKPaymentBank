package com.bank.skpaymentbank.service;

import com.bank.skpaymentbank.entity.BankAccount;
import com.bank.skpaymentbank.entity.Transaction;
import com.bank.skpaymentbank.repository.BankAccountRepository;
import com.bank.skpaymentbank.repository.LedgerEntryRepository;
import com.bank.skpaymentbank.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LedgerServiceTest {

    @Mock
    private BankAccountRepository bankAccountRepository;

    @Mock
    private LedgerEntryRepository ledgerEntryRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private LedgerService ledgerService;

    private BankAccount sourceAccount;
    private BankAccount targetAccount;

    @BeforeEach
    void setUp() {
        sourceAccount = BankAccount.builder()
                .id(1L)
                .accountNumber("30111111111")
                .availableBalance(new BigDecimal("5000.00"))
                .ledgerBalance(new BigDecimal("5000.00"))
                .status("ACTIVE")
                .build();

        targetAccount = BankAccount.builder()
                .id(2L)
                .accountNumber("30222222222")
                .availableBalance(new BigDecimal("1000.00"))
                .ledgerBalance(new BigDecimal("1000.00"))
                .status("ACTIVE")
                .build();
    }

    @Test
    void testExecuteDoubleEntryTransaction_Success() {
        when(bankAccountRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Transaction tx = ledgerService.executeDoubleEntryTransaction(
                sourceAccount,
                targetAccount,
                new BigDecimal("1500.00"),
                BigDecimal.ZERO,
                "INTERNAL_TRANSFER",
                "Test Payment",
                "KEY_123",
                targetAccount.getAccountNumber(),
                "SKBK0000001",
                "Recipient Name"
        );

        assertNotNull(tx);
        assertEquals("SUCCESS", tx.getStatus());
        assertEquals(new BigDecimal("1500.00"), tx.getAmount());

        // Verify Balances updated correctly
        assertEquals(new BigDecimal("3500.00"), sourceAccount.getAvailableBalance());
        assertEquals(new BigDecimal("2500.00"), targetAccount.getAvailableBalance());
    }

    @Test
    void testExecuteDoubleEntryTransaction_InsufficientFunds() {
        assertThrows(IllegalStateException.class, () -> {
            ledgerService.executeDoubleEntryTransaction(
                    sourceAccount,
                    targetAccount,
                    new BigDecimal("10000.00"), // Exceeds balance
                    BigDecimal.ZERO,
                    "INTERNAL_TRANSFER",
                    "Exceeding Transfer",
                    "KEY_999",
                    targetAccount.getAccountNumber(),
                    "SKBK0000001",
                    "Recipient Name"
            );
        });
    }
}
