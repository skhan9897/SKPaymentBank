package com.bank.skpaymentbank.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "transaction_ref", nullable = false, unique = true, length = 64)
    private String transactionRef;

    @Column(name = "idempotency_key", unique = true, length = 100)
    private String idempotencyKey;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_account_id")
    private BankAccount fromAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_account_id")
    private BankAccount toAccount;

    @Column(name = "external_account_number", length = 50)
    private String externalAccountNumber;

    @Column(name = "external_ifsc", length = 11)
    private String externalIfsc;

    @Column(name = "external_counterparty_name", length = 150)
    private String externalCounterpartyName;

    @Column(name = "transaction_type", nullable = false, length = 30)
    private String transactionType; // INTERNAL_TRANSFER, UPI, IMPS, NEFT, RTGS, BILL_PAY, REVERSAL, FEE

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal charge = BigDecimal.ZERO;

    @Column(nullable = false, length = 30)
    private String status; // PENDING, SUCCESS, FAILED, REVERSED, REFUNDED

    private String remarks;

    @Column(unique = true, length = 50)
    private String rrn;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
