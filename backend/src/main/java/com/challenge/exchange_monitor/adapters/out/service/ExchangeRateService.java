package com.challenge.exchange_monitor.adapters.out.service;

import com.challenge.exchange_monitor.adapters.out.repository.SpringDataExchangeRateRepository;
import com.challenge.exchange_monitor.adapters.out.repository.entity.ExchangeRateEntity;
import com.challenge.exchange_monitor.core.domain.ExchangeRate;
import com.challenge.exchange_monitor.core.ports.out.ExchangeRatePort;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class ExchangeRateService implements ExchangeRatePort {

    private final SpringDataExchangeRateRepository exchangeRateRepository;

    public ExchangeRateService(SpringDataExchangeRateRepository exchangeRateRepository) {
        this.exchangeRateRepository = exchangeRateRepository;
    }

    @Override
    public void save(ExchangeRate rate) {
        ExchangeRateEntity entity = new ExchangeRateEntity(
                rate.currencyPair(),
                rate.rate(),
                rate.fetchedAt()
        );
        exchangeRateRepository.save(entity);
    }

    @Override
    public Optional<ExchangeRate> findLatest() {
        return exchangeRateRepository.findFirstByOrderByFetchedAtDesc()
                .map(entity -> new ExchangeRate(
                        entity.getId(),
                        entity.getCurrencyPair(),
                        entity.getRate(),
                        entity.getFetchedAt()
                ));
    }

    @Override
    public List<ExchangeRate> findByPeriod(Instant startDate, Instant endDate) {
        return exchangeRateRepository.findByFetchedAtBetweenOrderByFetchedAtDesc(startDate, endDate)
                .stream()
                .map(entity -> new ExchangeRate(
                        entity.getId(),
                        entity.getCurrencyPair(),
                        entity.getRate(),
                        entity.getFetchedAt()
                ))
                .toList();
    }
}