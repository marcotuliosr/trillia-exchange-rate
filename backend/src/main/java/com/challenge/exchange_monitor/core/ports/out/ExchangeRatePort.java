package com.challenge.exchange_monitor.core.ports.out;

import com.challenge.exchange_monitor.core.domain.ExchangeRate;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ExchangeRatePort {

    void save(ExchangeRate rate);

    Optional<ExchangeRate> findLatest();
    List<ExchangeRate> findByPeriod(Instant startDate, Instant endDate);
}