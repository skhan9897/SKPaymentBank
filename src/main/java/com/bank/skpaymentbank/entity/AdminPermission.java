package com.bank.skpaymentbank.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "admin_permissions", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"module", "action"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminPermission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String module;

    @Column(nullable = false, length = 50)
    private String action;

    private String description;
}
