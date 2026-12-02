package com.bank.skpaymentbank.controller.admin;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/documents")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminDocumentController {

    @GetMapping
    public ResponseEntity<?> getAllGeneratedDocuments() {
        return ResponseEntity.ok(List.of(Map.of(
                "documentId", "DOC_1009823",
                "documentType", "PAYMENT_RECEIPT",
                "customerName", "Ramesh Kumar Sharma",
                "createdAt", LocalDateTime.now().toString(),
                "status", "GENERATED"
        )));
    }
}
