package com.challenge.exchange_monitor.application.usecases;

import com.challenge.exchange_monitor.core.domain.ExchangeRate;
import com.challenge.exchange_monitor.core.ports.out.ExchangeRatePort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

@Service
public class GetExchangeRateUseCase {

    private static final ZoneId BRAZIL_ZONE = ZoneId.of("America/Sao_Paulo");

    private final ExchangeRatePort repository;

    public GetExchangeRateUseCase(ExchangeRatePort repository) {
        this.repository = repository;
    }

    public Optional<ExchangeRate> getLatest() {
        return repository.findLatest();
    }

    public List<ExchangeRate> getHistory(LocalDate start, LocalDate end) {
        return repository.findByPeriod(
                start.atStartOfDay(BRAZIL_ZONE).toInstant(),
                end.atTime(23, 59, 59).atZone(BRAZIL_ZONE).toInstant()
        );
    }
}