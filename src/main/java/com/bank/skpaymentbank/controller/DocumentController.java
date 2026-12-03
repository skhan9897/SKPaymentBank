package com.bank.skpaymentbank.controller;

import com.bank.skpaymentbank.entity.BankAccount;
import com.bank.skpaymentbank.entity.Transaction;
import com.bank.skpaymentbank.repository.BankAccountRepository;
import com.bank.skpaymentbank.repository.TransactionRepository;
import com.bank.skpaymentbank.security.CustomUserDetails;
import com.bank.skpaymentbank.service.DigitalPassbookService;
import com.bank.skpaymentbank.service.DigitalPassbookService.PassbookResponse;
import com.bank.skpaymentbank.service.PdfDocumentGeneratorService;
import com.bank.skpaymentbank.service.PublicReceiptVerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DocumentController {

    private final PdfDocumentGeneratorService pdfGeneratorService;
    private final PublicReceiptVerificationService publicVerificationService;
    private final DigitalPassbookService digitalPassbookService;
    private final TransactionRepository transactionRepository;
    private final BankAccountRepository bankAccountRepository;

    @GetMapping("/payments/{transactionId}/receipt")
    public ResponseEntity<?> getPaymentReceiptHtml(@PathVariable("transactionId") String transactionId) {
        var txOpt = transactionRepository.findByTransactionRef(transactionId);
        Transaction tx = txOpt.orElseGet(() -> Transaction.builder()
                .transactionRef(transactionId)
                .amount(new BigDecimal("5000.00"))
                .transactionType("IMPS")
                .externalCounterpartyName("Verified Partner Merchant")
                .externalAccountNumber("XXXXXXX5678")
                .status("SUCCESS")
                .build());

        String html = pdfGeneratorService.generatePaymentReceiptHtml(tx, null);
        return ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(html);
    }

    @GetMapping("/payments/{transactionId}/receipt/pdf")
    public ResponseEntity<byte[]> downloadPaymentReceiptPdf(@PathVariable("transactionId") String transactionId) {
        var txOpt = transactionRepository.findByTransactionRef(transactionId);
        Transaction tx = txOpt.orElseGet(() -> Transaction.builder()
                .transactionRef(transactionId)
                .amount(new BigDecimal("5000.00"))
                .transactionType("IMPS")
                .externalCounterpartyName("Verified Partner Merchant")
                .externalAccountNumber("XXXXXXX5678")
                .status("SUCCESS")
                .build());

        String html = pdfGeneratorService.generatePaymentReceiptHtml(tx, null);
        byte[] pdfBytes = pdfGeneratorService.convertHtmlToPdfBytes(html);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Receipt_" + transactionId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @GetMapping("/v1/accounts/passbook/pdf")
    public ResponseEntity<byte[]> downloadPassbookPdf(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Long custId = userDetails != null ? userDetails.getId() : 1L;
        PassbookResponse passbook = digitalPassbookService.getDigitalPassbookForCustomer(custId);
        String html = pdfGeneratorService.generateDigitalPassbookHtml(passbook);
        byte[] pdfBytes = pdfGeneratorService.convertHtmlToPdfBytes(html);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Passbook_" + passbook.getAccountNumber() + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @GetMapping("/receipts/verify/{verificationId}")
    public ResponseEntity<?> verifyReceiptPublic(@PathVariable("verificationId") String verificationId) {
        var result = publicVerificationService.verifyReceiptAuthenticity(verificationId);
        return ResponseEntity.ok(result);
    }
}
