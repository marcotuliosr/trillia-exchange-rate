package com.challenge.exchange_monitor.adapters.out.repository.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "exchange_rates")
@Getter
@Setter
@NoArgsConstructor
public class ExchangeRateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String currencyPair;

    @Column(nullable = false, precision = 10, scale = 4)
    private BigDecimal rate;

    @Column(nullable = false)
    private Instant fetchedAt;

    public ExchangeRateEntity(String currencyPair, BigDecimal rate, Instant fetchedAt) {
        this.currencyPair = currencyPair;
        this.rate = rate;
        this.fetchedAt = fetchedAt;
    }
}