package com.bank.skpaymentbank.controller;

import com.bank.skpaymentbank.entity.Customer;
import com.bank.skpaymentbank.entity.SupportTicket;
import com.bank.skpaymentbank.repository.CustomerRepository;
import com.bank.skpaymentbank.repository.SupportTicketRepository;
import com.bank.skpaymentbank.security.CustomUserDetails;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/support")
@RequiredArgsConstructor
public class CustomerSupportController {

    private final SupportTicketRepository supportTicketRepository;
    private final CustomerRepository customerRepository;

    @Data
    public static class TicketReq {
        private String category; // FAILED_PAYMENT, DEBIT_CARD, LOAN, ACCOUNT, DISPUTE
        private String subject;
        private String description;
    }

    @PostMapping("/tickets")
    public ResponseEntity<?> createSupportTicket(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody TicketReq req
    ) {
        Long custId = userDetails != null ? userDetails.getId() : 1L;
        Customer cust = customerRepository.findById(custId).orElse(null);

        String ticketNum = "TKT" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        SupportTicket ticket = SupportTicket.builder()
                .ticketNumber(ticketNum)
                .customer(cust)
                .category(req.getCategory() != null ? req.getCategory() : "ACCOUNT")
                .subject(req.getSubject() != null ? req.getSubject() : "Banking Assistance")
                .description(req.getDescription() != null ? req.getDescription() : "Customer Query")
                .status("OPEN")
                .build();

        ticket = supportTicketRepository.save(ticket);
        return ResponseEntity.ok(Map.of("message", "Support Ticket Created", "ticketNumber", ticket.getTicketNumber(), "status", "OPEN"));
    }

    @GetMapping("/my-tickets")
    public ResponseEntity<?> getMyTickets(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Long custId = userDetails != null ? userDetails.getId() : 1L;
        List<SupportTicket> tickets = supportTicketRepository.findByCustomerId(custId);
        return ResponseEntity.ok(tickets);
    }
}
