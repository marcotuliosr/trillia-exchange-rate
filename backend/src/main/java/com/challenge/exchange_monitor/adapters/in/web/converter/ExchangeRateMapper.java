package com.challenge.exchange_monitor.adapters.in.web.converter;

import com.challenge.exchange_monitor.adapters.in.web.response.ExchangeRateResponse;
import com.challenge.exchange_monitor.core.domain.ExchangeRate;

public class ExchangeRateMapper {

    private ExchangeRateMapper() {}

    public static ExchangeRateResponse toResponse(ExchangeRate domain) {
        return new ExchangeRateResponse(
                domain.id().toString(),
                domain.baseCurrency(),
                domain.quoteCurrency(),
                domain.rate(),
                domain.fetchedAt()
        );
    }
}