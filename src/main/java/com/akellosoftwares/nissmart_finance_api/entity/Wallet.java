package com.akellosoftwares.nissmart_finance_api.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "wallets")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Wallet {

    @Id
    @GeneratedValue
    private UUID id;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;


    @Builder.Default
    @Column(nullable = false)
    private String currency = "KES";

    @Builder.Default
    @Column(name = "cached_balance",nullable = false)
    private BigDecimal cachedBalance = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "created_at",nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
