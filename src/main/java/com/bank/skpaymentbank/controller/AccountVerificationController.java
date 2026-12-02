package com.bank.skpaymentbank.controller;

import com.bank.skpaymentbank.service.AccountVerificationService;
import com.bank.skpaymentbank.service.BeneficiaryVerificationService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AccountVerificationController {

    private final AccountVerificationService accountVerificationService;
    private final BeneficiaryVerificationService beneficiaryVerificationService;

    @Data
    public static class VerifyAccountReq {
        private String accountNumber;
        private String ifsc;
    }

    @Data
    public static class VerifyBeneficiaryReq {
        private String accountNumber;
        private String ifsc;
        private String nickname;
    }

    @PostMapping("/accounts/verify")
    public ResponseEntity<?> verifyAccount(@RequestBody VerifyAccountReq req) {
        var result = accountVerificationService.verifyAccount(req.getAccountNumber(), req.getIfsc());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/beneficiaries/verify")
    public ResponseEntity<?> verifyBeneficiary(@RequestBody VerifyBeneficiaryReq req) {
        var result = beneficiaryVerificationService.addAndVerifyBeneficiary(req.getAccountNumber(), req.getIfsc(), req.getNickname());
        return ResponseEntity.ok(result);
    }
}
