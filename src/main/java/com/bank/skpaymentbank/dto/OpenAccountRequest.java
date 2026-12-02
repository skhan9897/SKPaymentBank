package com.bank.skpaymentbank.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class OpenAccountRequest {

    // Step 1: Personal Details
    @NotBlank(message = "Full Name is required")
    private String fullName;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid 10-digit Indian mobile number")
    private String mobile;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email address")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    private LocalDate dateOfBirth;

    // Step 2: Address
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String pincode;

    // Step 3: Identity & KYC
    @NotBlank(message = "PAN Number is required")
    private String panNumber;

    @NotBlank(message = "Aadhaar Number is required")
    private String aadhaarMasked;

    private String nomineeName;
    private String nomineeRelation;

    // Step 4: Account Product
    private String accountType = "SAVINGS"; // SAVINGS, CURRENT
    private BigDecimal initialDeposit = new BigDecimal("1000.00");
}
