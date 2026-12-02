package com.bank.skpaymentbank.controller;

import com.bank.skpaymentbank.entity.BankAccount;
import com.bank.skpaymentbank.entity.Card;
import com.bank.skpaymentbank.repository.BankAccountRepository;
import com.bank.skpaymentbank.repository.CardRepository;
import com.bank.skpaymentbank.repository.CustomerRepository;
import com.bank.skpaymentbank.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardRepository cardRepository;
    private final BankAccountRepository bankAccountRepository;
    private final CustomerRepository customerRepository;

    @GetMapping("/my-cards")
    public ResponseEntity<?> getMyCards(@AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));

        List<Card> cards = cardRepository.findByCustomerId(userDetails.getId());
        if (cards.isEmpty()) {
            List<BankAccount> accounts = bankAccountRepository.findByCustomerId(userDetails.getId());
            if (!accounts.isEmpty()) {
                BankAccount acc = accounts.get(0);
                var customer = customerRepository.findById(userDetails.getId()).orElseThrow();
                String masked = "4532 **** **** " + (1000 + new Random().nextInt(9000));
                Card newCard = Card.builder()
                        .customer(customer)
                        .account(acc)
                        .cardNumberMasked(masked)
                        .cardToken("TOKEN_" + UUID.randomUUID())
                        .expiryMonth("12")
                        .expiryYear("2029")
                        .cardType("VIRTUAL")
                        .cardNetwork("RUPAY")
                        .status("ACTIVE")
                        .build();

                cardRepository.save(newCard);
                cards = List.of(newCard);
            }
        }
        return ResponseEntity.ok(cards);
    }
}
