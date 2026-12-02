package com.bank.skpaymentbank.controller.admin;

import com.bank.skpaymentbank.security.CustomUserDetails;
import com.bank.skpaymentbank.service.AdminAuditService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/app-control")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminAppControlController {

    private final AdminAuditService adminAuditService;

    @Value("${app.maintenance.enabled:false}")
    private boolean maintenanceEnabled;

    @Value("${app.android.version-code:100}")
    private int androidVersionCode;

    @Value("${app.android.version-name:1.0.0}")
    private String androidVersionName;

    @Data
    public static class MaintenanceToggleRequest {
        private boolean enabled;
        private String message;
    }

    @GetMapping("/status")
    public ResponseEntity<?> getAppControlStatus() {
        return ResponseEntity.ok(Map.of(
                "maintenanceEnabled", maintenanceEnabled,
                "androidVersionCode", androidVersionCode,
                "androidVersionName", androidVersionName,
                "minSupportedVersion", 100,
                "backendHealth", "UP",
                "databaseHealth", "UP",
                "redisHealth", "UP"
        ));
    }

    @PostMapping("/maintenance/toggle")
    public ResponseEntity<?> toggleMaintenance(
            @AuthenticationPrincipal CustomUserDetails adminDetails,
            @RequestBody MaintenanceToggleRequest req
    ) {
        this.maintenanceEnabled = req.isEnabled();

        adminAuditService.logAdminAction(
                adminDetails != null ? adminDetails.getId() : 1L,
                adminDetails != null ? adminDetails.getUsername() : "admin",
                "SUPER_ADMIN",
                "TOGGLE_MAINTENANCE_MODE",
                "APP_CONTROL",
                "SYSTEM",
                "127.0.0.1",
                "Maintenance set to " + req.isEnabled() + ": " + req.getMessage()
        );

        return ResponseEntity.ok(Map.of(
                "maintenanceEnabled", this.maintenanceEnabled,
                "message", req.getMessage() != null ? req.getMessage() : "Maintenance mode toggled"
        ));
    }
}
