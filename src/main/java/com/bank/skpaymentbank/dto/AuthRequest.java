package com.bank.skpaymentbank.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuthRequest {
    @NotBlank(message = "Identifier (mobile/email/username) is required")
    private String identifier;

    @NotBlank(message = "Password is required")
    private String password;
}
