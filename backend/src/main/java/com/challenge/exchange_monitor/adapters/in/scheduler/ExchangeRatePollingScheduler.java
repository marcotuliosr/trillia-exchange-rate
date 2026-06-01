package com.challenge.exchange_monitor.adapters.in.scheduler;

import com.challenge.exchange_monitor.application.usecases.SyncExchangeRateUseCase;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ExchangeRatePollingScheduler {

    private final SyncExchangeRateUseCase syncExchangeRateUseCase;

    public ExchangeRatePollingScheduler(SyncExchangeRateUseCase syncExchangeRateUseCase) {
        this.syncExchangeRateUseCase = syncExchangeRateUseCase;
    }

    @Scheduled(fixedRateString = "${polling.interval.ms:60000}")
    public void pollExternalApi() {
        syncExchangeRateUseCase.execute();
    }
}