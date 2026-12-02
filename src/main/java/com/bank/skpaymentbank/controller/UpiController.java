package com.bank.skpaymentbank.controller;

import com.bank.skpaymentbank.entity.BankAccount;
import com.bank.skpaymentbank.entity.UpiProfile;
import com.bank.skpaymentbank.repository.BankAccountRepository;
import com.bank.skpaymentbank.repository.CustomerRepository;
import com.bank.skpaymentbank.repository.UpiProfileRepository;
import com.bank.skpaymentbank.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/upi")
@RequiredArgsConstructor
public class UpiController {

    private final UpiProfileRepository upiProfileRepository;
    private final BankAccountRepository bankAccountRepository;
    private final CustomerRepository customerRepository;

    @GetMapping("/profile")
    public ResponseEntity<?> getUpiProfile(@AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));

        Optional<UpiProfile> profileOpt = upiProfileRepository.findByCustomerIdAndIsDefaultTrue(userDetails.getId());
        if (profileOpt.isPresent()) {
            UpiProfile p = profileOpt.get();
            return ResponseEntity.ok(Map.of(
                    "vpa", p.getVpa(),
                    "qrPayload", p.getQrPayload(),
                    "accountNumber", p.getAccount().getAccountNumber(),
                    "ifsc", p.getAccount().getIfsc()
            ));
        }

        // Auto-create default VPA if missing
        List<BankAccount> accounts = bankAccountRepository.findByCustomerId(userDetails.getId());
        if (accounts.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "No linked bank account found"));
        }
        BankAccount acc = accounts.get(0);
        String defaultVpa = userDetails.getUsername() + "@skbank";

        var customer = customerRepository.findById(userDetails.getId()).orElseThrow();
        String qrPayload = "upi://pay?pa=" + defaultVpa + "&pn=" + customer.getFullName() + "&mc=0000&mode=02&orgid=000000";

        UpiProfile newProfile = UpiProfile.builder()
                .customer(customer)
                .account(acc)
                .vpa(defaultVpa)
                .qrPayload(qrPayload)
                .isDefault(true)
                .build();

        newProfile = upiProfileRepository.save(newProfile);

        return ResponseEntity.ok(Map.of(
                "vpa", newProfile.getVpa(),
                "qrPayload", newProfile.getQrPayload(),
                "accountNumber", acc.getAccountNumber(),
                "ifsc", acc.getIfsc()
        ));
    }
}
