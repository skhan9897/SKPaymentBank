package com.bank.skpaymentbank.controller;

import com.bank.skpaymentbank.entity.BankDirectory;
import com.bank.skpaymentbank.repository.BankDirectoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/banks")
@RequiredArgsConstructor
public class BankDirectoryController {

    private final BankDirectoryRepository bankDirectoryRepository;

    @GetMapping("/directory")
    public ResponseEntity<List<BankDirectory>> getActiveBankDirectory() {
        return ResponseEntity.ok(bankDirectoryRepository.findByIsActiveTrue());
    }

    @GetMapping("/search")
    public ResponseEntity<List<BankDirectory>> searchBanks(@RequestParam("q") String query) {
        if (query == null || query.isBlank()) {
            return ResponseEntity.ok(bankDirectoryRepository.findByIsActiveTrue());
        }
        return ResponseEntity.ok(bankDirectoryRepository.findByBankNameContainingIgnoreCase(query));
    }
}
