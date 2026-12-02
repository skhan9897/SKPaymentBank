package com.bank.skpaymentbank.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "provider_integrations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProviderIntegration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "provider_name", nullable = false, unique = true, length = 100)
    private String providerName;

    @Column(name = "is_enabled", nullable = false)
    @Builder.Default
    private Boolean isEnabled = true;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String mode = "SANDBOX";

    @Column(name = "api_key_masked", length = 50)
    private String apiKeyMasked;

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String status = "HEALTHY";

    @Column(name = "last_health_check")
    private LocalDateTime lastHealthCheck;
}
