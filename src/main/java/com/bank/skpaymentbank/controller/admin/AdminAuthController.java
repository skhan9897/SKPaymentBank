package com.bank.skpaymentbank.controller.admin;

import com.bank.skpaymentbank.entity.AdminUser;
import com.bank.skpaymentbank.repository.AdminUserRepository;
import com.bank.skpaymentbank.security.CustomUserDetails;
import com.bank.skpaymentbank.security.JwtUtils;
import com.bank.skpaymentbank.service.AdminAuditService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AdminAuditService adminAuditService;

    @Data
    public static class AdminLoginRequest {
        private String adminId; // SKB-ADMIN-000001 or admin
        private String password;
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginAdmin(@RequestBody AdminLoginRequest req) {
        String inputId = req.getAdminId();
        String password = req.getPassword();

        if (inputId == null || inputId.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Admin ID is required"));
        }

        // Search Admin by Admin ID (e.g. SKB-ADMIN-000001) or Username (e.g. admin)
        Optional<AdminUser> adminOpt = adminUserRepository.findByAdminId(inputId)
                .or(() -> adminUserRepository.findByUsername(inputId));

        if (adminOpt.isEmpty()) {
            adminAuditService.logAdminAction(
                    0L, inputId, "UNKNOWN", "ADMIN_LOGIN_FAILED", "AUTH", inputId, "127.0.0.1", "Admin ID not found"
            );
            return ResponseEntity.status(401).body(Map.of("error", "Invalid Admin ID or Password"));
        }

        AdminUser admin = adminOpt.get();
        if (!passwordEncoder.matches(password, admin.getPasswordHash())) {
            adminAuditService.logAdminAction(
                    admin.getId(), admin.getUsername(), admin.getRole(), "ADMIN_LOGIN_FAILED", "AUTH", admin.getAdminId(), "127.0.0.1", "Invalid password"
            );
            return ResponseEntity.status(401).body(Map.of("error", "Invalid Admin ID or Password"));
        }

        String token = jwtUtils.generateToken(admin.getUsername(), admin.getRole());

        adminAuditService.logAdminAction(
                admin.getId(), admin.getUsername(), admin.getRole(), "ADMIN_LOGIN_SUCCESS", "AUTH", admin.getAdminId(), "127.0.0.1", "Successful Super Admin login"
        );

        return ResponseEntity.ok(Map.of(
                "accessToken", token,
                "refreshToken", token,
                "adminId", admin.getAdminId() != null ? admin.getAdminId() : "SKB-ADMIN-000001",
                "username", admin.getUsername(),
                "fullName", admin.getFullName(),
                "role", admin.getRole(),
                "mustChangePassword", admin.getMustChangePassword()
        ));
    }
}
