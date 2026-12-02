package com.bank.skpaymentbank.service;

import com.bank.skpaymentbank.service.AccountVerificationService.AccountVerificationResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BeneficiaryVerificationService {

    private final AccountVerificationService accountVerificationService;

    public Map<String, Object> addAndVerifyBeneficiary(String accountNumber, String ifsc, String nickname) {
        AccountVerificationResult verification = accountVerificationService.verifyAccount(accountNumber, ifsc);
        return Map.of(
                "beneficiaryName", verification.getHolderName(),
                "bankName", verification.getBankName(),
                "ifsc", verification.getIfsc(),
                "maskedAccountNumber", verification.getMaskedAccountNumber(),
                "status", verification.getStatus(),
                "coolingPeriodEndsAt", LocalDateTime.now().plusHours(2).toString(),
                "providerReference", verification.getProviderReference()
        );
    }
}
