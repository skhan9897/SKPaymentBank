package com.bank.skpaymentbank.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private BankAccount account;

    @Column(name = "card_number_masked", nullable = false, length = 19)
    private String cardNumberMasked;

    @Column(name = "card_token", nullable = false, unique = true, length = 100)
    private String cardToken;

    @Column(name = "expiry_month", nullable = false, length = 2)
    private String expiryMonth;

    @Column(name = "expiry_year", nullable = false, length = 4)
    private String expiryYear;

    @Column(name = "card_type", nullable = false, length = 20)
    @Builder.Default
    private String cardType = "VIRTUAL";

    @Column(name = "card_network", nullable = false, length = 20)
    @Builder.Default
    private String cardNetwork = "RUPAY";

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String status = "ACTIVE"; // ACTIVE, BLOCKED, LOCKED

    @Column(name = "daily_atm_limit", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal dailyAtmLimit = new BigDecimal("25000.00");

    @Column(name = "daily_pos_limit", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal dailyPosLimit = new BigDecimal("100000.00");

    @Column(name = "online_enabled")
    @Builder.Default
    private Boolean onlineEnabled = true;

    @Column(name = "international_enabled")
    @Builder.Default
    private Boolean internationalEnabled = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
