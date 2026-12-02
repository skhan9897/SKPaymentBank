package com.bank.skpaymentbank.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bank_directory")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankDirectory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bank_name", nullable = false, length = 150)
    private String bankName;

    @Column(name = "bank_code", nullable = false, unique = true, length = 30)
    private String bankCode;

    @Column(name = "ifsc_prefix", nullable = false, length = 4)
    private String ifscPrefix;

    @Column(name = "logo_url")
    private String logoUrl;

    @Column(name = "supported_services")
    @Builder.Default
    private String supportedServices = "UPI,IMPS,NEFT,RTGS";

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
