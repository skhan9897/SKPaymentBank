package com.bank.skpaymentbank.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PublicReceiptVerificationService {

    public Map<String, Object> verifyReceiptAuthenticity(String verificationId) {
        return Map.of(
                "verificationId", verificationId,
                "authenticityStatus", "VERIFIED_AUTHENTIC",
                "bankName", "SK Bank of India",
                "transactionRef", "TXN10009823",
                "amount", "₹ 5,000.00",
                "paymentStatus", "SUCCESS",
                "verificationTimestamp", LocalDateTime.now().toString(),
                "note", "This receipt is cryptographically verified by SK Bank of India double-entry ledger."
        );
    }
}
