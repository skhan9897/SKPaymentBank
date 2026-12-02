package com.bank.skpaymentbank.controller;

import com.bank.skpaymentbank.entity.BankAccount;
import com.bank.skpaymentbank.entity.ChatMessage;
import com.bank.skpaymentbank.entity.Customer;
import com.bank.skpaymentbank.entity.Transaction;
import com.bank.skpaymentbank.repository.BankAccountRepository;
import com.bank.skpaymentbank.repository.ChatMessageRepository;
import com.bank.skpaymentbank.repository.CustomerRepository;
import com.bank.skpaymentbank.security.CustomUserDetails;
import com.bank.skpaymentbank.service.LedgerService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatMessageRepository chatMessageRepository;
    private final CustomerRepository customerRepository;
    private final BankAccountRepository bankAccountRepository;
    private final LedgerService ledgerService;

    @Data
    public static class SendMessageRequest {
        private String receiverMobile;
        private String content;
    }

    @Data
    public static class SendMoneyChatRequest {
        private String receiverMobile;
        private BigDecimal amount;
        private String remarks;
    }

    @GetMapping("/messages")
    public ResponseEntity<?> getConversation(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam("receiverMobile") String receiverMobile
    ) {
        if (userDetails == null) return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));

        var sender = customerRepository.findById(userDetails.getId()).orElseThrow();
        var receiverOpt = customerRepository.findByMobile(receiverMobile);
        if (receiverOpt.isEmpty()) {
            return ResponseEntity.ok(List.of());
        }

        Customer receiver = receiverOpt.get();
        List<ChatMessage> messages = chatMessageRepository.findConversationMessages(sender.getId(), receiver.getId());
        return ResponseEntity.ok(messages);
    }

    @PostMapping("/send")
    public ResponseEntity<?> sendTextMessage(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody SendMessageRequest req
    ) {
        if (userDetails == null) return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));

        var sender = customerRepository.findById(userDetails.getId()).orElseThrow();
        var receiver = customerRepository.findByMobile(req.getReceiverMobile())
                .orElseThrow(() -> new IllegalArgumentException("Receiver mobile not found"));

        ChatMessage msg = ChatMessage.builder()
                .sender(sender)
                .receiver(receiver)
                .messageType("TEXT")
                .content(req.getContent())
                .status("SUCCESS")
                .build();

        msg = chatMessageRepository.save(msg);
        return ResponseEntity.ok(msg);
    }

    @PostMapping("/pay")
    public ResponseEntity<?> sendMoneyInChat(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody SendMoneyChatRequest req
    ) {
        if (userDetails == null) return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));

        var sender = customerRepository.findById(userDetails.getId()).orElseThrow();
        var receiver = customerRepository.findByMobile(req.getReceiverMobile())
                .orElseThrow(() -> new IllegalArgumentException("Recipient not registered with SK Bank"));

        List<BankAccount> senderAccs = bankAccountRepository.findByCustomerId(sender.getId());
        if (senderAccs.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Sender bank account not found"));
        }
        BankAccount fromAcc = senderAccs.get(0);

        List<BankAccount> receiverAccs = bankAccountRepository.findByCustomerId(receiver.getId());
        BankAccount toAcc = receiverAccs.isEmpty() ? null : receiverAccs.get(0);

        try {
            // Execute real Double-Entry Ledger Transfer
            Transaction tx = ledgerService.executeDoubleEntryTransaction(
                    fromAcc,
                    toAcc,
                    req.getAmount(),
                    BigDecimal.ZERO,
                    "CHAT_PAYMENT",
                    req.getRemarks() != null ? req.getRemarks() : "Chat Payment to " + receiver.getFullName(),
                    UUID.randomUUID().toString(),
                    toAcc != null ? toAcc.getAccountNumber() : req.getReceiverMobile(),
                    "SKBK0000001",
                    receiver.getFullName()
            );

            // Record Payment Chat Message
            ChatMessage chatMsg = ChatMessage.builder()
                    .sender(sender)
                    .receiver(receiver)
                    .messageType("PAYMENT")
                    .content("Paid ₹" + req.getAmount() + " via SK Payment Chat")
                    .amount(req.getAmount())
                    .transactionRef(tx.getTransactionRef())
                    .status("SUCCESS")
                    .build();

            chatMsg = chatMessageRepository.save(chatMsg);

            return ResponseEntity.ok(Map.of(
                    "status", "SUCCESS",
                    "chatMessage", chatMsg,
                    "transactionRef", tx.getTransactionRef(),
                    "rrn", tx.getRrn(),
                    "amount", req.getAmount(),
                    "senderBalance", fromAcc.getAvailableBalance()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
