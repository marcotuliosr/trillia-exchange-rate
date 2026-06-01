package com.challenge.exchange_monitor.core.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ExchangeRate(
        UUID id,
        String currencyPair,
        BigDecimal rate,
        Instant fetchedAt
) {
    public String baseCurrency() {
        return currencyPair.split("-")[0];
    }

    public String quoteCurrency() {
        return currencyPair.split("-")[1];
    }
}