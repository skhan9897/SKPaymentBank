package com.bank.skpaymentbank.controller;

import com.bank.skpaymentbank.entity.BankAccount;
import com.bank.skpaymentbank.entity.Customer;
import com.bank.skpaymentbank.repository.BankAccountRepository;
import com.bank.skpaymentbank.repository.BankDirectoryRepository;
import com.bank.skpaymentbank.repository.CustomerRepository;
import com.bank.skpaymentbank.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping("/customers")
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.ok(customerRepository.findAll());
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

    @GetMapping("/transactions")
    public ResponseEntity<?> getAllTransactions() {
        return ResponseEntity.ok(transactionRepository.findAllByOrderByCreatedAtDesc());
    }

    @GetMapping("/banks")
    public ResponseEntity<?> getAllBanks() {
        return ResponseEntity.ok(bankDirectoryRepository.findAll());
    }
}
