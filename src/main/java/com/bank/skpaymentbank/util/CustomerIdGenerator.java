package com.bank.skpaymentbank.util;

import com.bank.skpaymentbank.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
@RequiredArgsConstructor
public class CustomerIdGenerator {

    private final CustomerRepository customerRepository;
    private final SecureRandom random = new SecureRandom();

    public String generateUniqueCustomerId() {
        int maxRetries = 10;
        for (int i = 0; i < maxRetries; i++) {
            // Generate SKB + 10 digits e.g. SKB102938475610
            long num = 1000000000L + (long)(random.nextDouble() * 8999999999L);
            String candidateId = "SKB" + num;

            if (!customerRepository.existsByCustomerNumber(candidateId)) {
                return candidateId;
            }
        }
        // Fallback with timestamp suffix to guarantee uniqueness
        return "SKB" + System.currentTimeMillis();
    }
}
