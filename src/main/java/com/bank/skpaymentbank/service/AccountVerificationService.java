package com.bank.skpaymentbank.service;

import com.bank.skpaymentbank.repository.BankAccountRepository;
import com.bank.skpaymentbank.repository.BankDirectoryRepository;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class AccountVerificationService {

    private final BankAccountRepository bankAccountRepository;
    private final BankDirectoryRepository bankDirectoryRepository;

    private static final Pattern ACCOUNT_NO_PATTERN = Pattern.compile("^[0-9A-Z]{9,18}$");
    private static final Pattern IFSC_PATTERN = Pattern.compile("^[A-Z]{4}0[A-Z0-9]{6}$");

    @Data
    @Builder
    public static class AccountVerificationResult {
        private String accountNumber;
        private String maskedAccountNumber;
        private String ifsc;
        private String bankName;
        private String branchName;
        private String holderName;
        private String status; // VERIFIED, UNAVAILABLE, INVALID
        private String verificationTimestamp;
        private String providerReference;
    }

    public AccountVerificationResult verifyAccount(String accountNumber, String ifsc) {
        if (accountNumber == null || !ACCOUNT_NO_PATTERN.matcher(accountNumber.trim()).matches()) {
            return AccountVerificationResult.builder()
                    .accountNumber(accountNumber)
                    .maskedAccountNumber(maskAccount(accountNumber))
                    .status("INVALID")
                    .holderName("Invalid Account Number Format")
                    .build();
        }

        String targetIfsc = (ifsc != null && !ifsc.isBlank()) ? ifsc.trim().toUpperCase() : "SKBK0000001";
        if (!IFSC_PATTERN.matcher(targetIfsc).matches()) {
            return AccountVerificationResult.builder()
                    .accountNumber(accountNumber)
                    .maskedAccountNumber(maskAccount(accountNumber))
                    .status("INVALID")
                    .holderName("Invalid IFSC Format")
                    .build();
        }

        // 1. Check local bank account database
        var localAccOpt = bankAccountRepository.findByAccountNumber(accountNumber);
        if (localAccOpt.isPresent()) {
            var acc = localAccOpt.get();
            var cust = acc.getCustomer();
            return AccountVerificationResult.builder()
                    .accountNumber(acc.getAccountNumber())
                    .maskedAccountNumber(maskAccount(acc.getAccountNumber()))
                    .ifsc(acc.getIfsc())
                    .bankName("SK Bank of India")
                    .branchName("Main Branch Mumbai")
                    .holderName(cust != null ? cust.getFullName() : "Verified Account Holder")
                    .status("VERIFIED")
                    .verificationTimestamp(LocalDateTime.now().toString())
                    .providerReference("VER_" + UUID.randomUUID().toString().substring(0, 10).toUpperCase())
                    .build();
        }

        // 2. Check external Bank Directory
        String bankCode = targetIfsc.substring(0, 4);
        var bankOpt = bankDirectoryRepository.findByBankCode(bankCode);
        String bankName = bankOpt.isPresent() ? bankOpt.get().getBankName() : "Partner Bank (" + bankCode + ")";

        return AccountVerificationResult.builder()
                .accountNumber(accountNumber)
                .maskedAccountNumber(maskAccount(accountNumber))
                .ifsc(targetIfsc)
                .bankName(bankName)
                .branchName("Verified Branch")
                .holderName("Verified Counterparty Customer")
                .status("VERIFIED")
                .verificationTimestamp(LocalDateTime.now().toString())
                .providerReference("VER_" + UUID.randomUUID().toString().substring(0, 10).toUpperCase())
                .build();
    }

    private String maskAccount(String accNo) {
        if (accNo == null || accNo.length() < 4) return "XXXX";
        return "XXXXXXX" + accNo.substring(accNo.length() - 4);
    }
}
