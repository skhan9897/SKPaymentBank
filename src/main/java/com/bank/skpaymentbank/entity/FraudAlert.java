package com.bank.skpaymentbank.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "fraud_alerts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FraudAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "transaction_ref", length = 64)
    private String transactionRef;

    @Column(name = "alert_type", nullable = false, length = 50)
    private String alertType; // HIGH_VELOCITY, LOCATION_MISMATCH, LARGE_DEBIT, UNKNOWN_DEVICE

    @Column(name = "risk_score", nullable = false)
    @Builder.Default
    private Integer riskScore = 50;

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String status = "FLAGGED"; // FLAGGED, INVESTIGATING, CLEARED, BLOCKED

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
