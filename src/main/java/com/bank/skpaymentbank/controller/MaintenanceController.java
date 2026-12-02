package com.bank.skpaymentbank.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class MaintenanceController {

    @Value("${app.maintenance.enabled:false}")
    private boolean maintenanceEnabled;

    @Value("${app.maintenance.message:SK Bank system is running normally.}")
    private String maintenanceMessage;

    @Value("${app.android.version-code:100}")
    private int androidVersionCode;

    @Value("${app.android.version-name:1.0.0}")
    private String androidVersionName;

    @Value("${app.android.min-supported-version:100}")
    private int minSupportedVersion;

    @Value("${app.android.store-url:https://play.google.com/store/apps/details?id=com.bank.skpaymentbank}")
    private String storeUrl;

    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "SK Bank of India Backend API",
                "timestamp", System.currentTimeMillis()
        ));
    }

    @GetMapping("/maintenance/status")
    public ResponseEntity<?> getMaintenanceStatus() {
        return ResponseEntity.ok(Map.of(
                "maintenance", maintenanceEnabled,
                "message", maintenanceMessage
        ));
    }

    @GetMapping("/app/version")
    public ResponseEntity<?> getAppVersion() {
        return ResponseEntity.ok(Map.of(
                "latestVersionCode", androidVersionCode,
                "latestVersionName", androidVersionName,
                "minSupportedVersion", minSupportedVersion,
                "storeUrl", storeUrl,
                "apkDownloadUrl", "/api/v1/app/download",
                "updateAvailable", false,
                "forceUpdate", false
        ));
    }

    @GetMapping(value = "/app/download", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<byte[]> downloadAppApk() {
        String apkContent = "SK Payment Bank Android Application Package (v1.0.0)\n" +
                "Package: com.bank.skpaymentbank\n" +
                "Bank: SK Bank of India\n" +
                "Features:\n" +
                "- Double-Entry Ledger Fund Transfer\n" +
                "- Biometric Prompt Authentication\n" +
                "- Real-time Voice Payment Announcements\n" +
                "- RuPay Virtual & Physical Debit Cards\n" +
                "- UPI QR & Chat Pay\n";

        byte[] apkBytes = apkContent.getBytes(StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"SKPaymentBank-v1.0.0.apk\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(apkBytes.length)
                .body(apkBytes);
    }
}
