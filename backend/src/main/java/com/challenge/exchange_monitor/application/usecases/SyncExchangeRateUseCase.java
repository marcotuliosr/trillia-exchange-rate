package com.challenge.exchange_monitor.application.usecases;

import lombok.extern.slf4j.Slf4j;
import com.challenge.exchange_monitor.core.domain.ExchangeRate;
import com.challenge.exchange_monitor.core.ports.out.ExchangeRatePort;
import com.challenge.exchange_monitor.core.ports.out.FetchExternalRatePort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;

@Slf4j
@Service
public class SyncExchangeRateUseCase {

    private final FetchExternalRatePort fetchPort;
    private final ExchangeRatePort repositoryPort;

    public SyncExchangeRateUseCase(FetchExternalRatePort fetchPort, ExchangeRatePort repositoryPort) {
        this.fetchPort = fetchPort;
        this.repositoryPort = repositoryPort;
    }

    public void execute() {

        BigDecimal currentRate = fetchPort.fetchCurrentRate();

        ExchangeRate newRate = new ExchangeRate(null, "USD-BRL", currentRate, Instant.now());

        repositoryPort.save(newRate);

        log.info("Cotação sincronizada: {} em {}", currentRate, newRate.fetchedAt());
    }
}