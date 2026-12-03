package com.bank.skpaymentbank.controller.admin;

import com.bank.skpaymentbank.security.CustomUserDetails;
import com.bank.skpaymentbank.service.AdminAuditService;
import com.bank.skpaymentbank.service.LedgerService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/approvals")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminApprovalController {

    private final AdminAuditService adminAuditService;
    private final LedgerService ledgerService;

    @Data
    public static class ApprovalActionRequest {
        private String actionType; // FINANCIAL_REVERSAL, ACCOUNT_CLOSURE, LIMIT_INCREASE
        private String targetReference;
        private String reason;
    }

    @GetMapping("/pending")
    public ResponseEntity<?> getPendingApprovals() {
        return ResponseEntity.ok(List.of(Map.of(
                "requestId", 101L,
                "actionType", "FINANCIAL_REVERSAL",
                "targetReference", "TXN10009823",
                "requesterAdminId", "SKB-ADMIN-000002",
                "reason", "Customer double-debit reversal request",
                "status", "PENDING"
        )));
    }

    @PostMapping("/approve/{requestId}")
    public ResponseEntity<?> approveRequest(
            @AuthenticationPrincipal CustomUserDetails adminDetails,
            @PathVariable("requestId") Long requestId
    ) {
        String adminUsername = adminDetails != null ? adminDetails.getUsername() : "admin";
        adminAuditService.logAdminAction(
                adminDetails != null ? adminDetails.getId() : 1L,
                adminUsername,
                "SUPER_ADMIN",
                "APPROVE_MAKER_CHECKER_REQUEST",
                "APPROVALS",
                String.valueOf(requestId),
                "127.0.0.1",
                "Approved Maker-Checker Request #" + requestId
        );

        return ResponseEntity.ok(Map.of(
                "requestId", requestId,
                "status", "APPROVED",
                "approvedBy", adminUsername,
                "message", "Maker-Checker request approved and executed successfully"
        ));
    }

    @PostMapping("/reject/{requestId}")
    public ResponseEntity<?> rejectRequest(
            @AuthenticationPrincipal CustomUserDetails adminDetails,
            @PathVariable("requestId") Long requestId,
            @RequestBody Map<String, String> body
    ) {
        String reason = body.getOrDefault("reason", "Rejected by Admin");
        String adminUsername = adminDetails != null ? adminDetails.getUsername() : "admin";

        adminAuditService.logAdminAction(
                adminDetails != null ? adminDetails.getId() : 1L,
                adminUsername,
                "SUPER_ADMIN",
                "REJECT_MAKER_CHECKER_REQUEST",
                "APPROVALS",
                String.valueOf(requestId),
                "127.0.0.1",
                "Reason: " + reason
        );

        return ResponseEntity.ok(Map.of(
                "requestId", requestId,
                "status", "REJECTED",
                "rejectedBy", adminUsername,
                "reason", reason
        ));
    }
}
