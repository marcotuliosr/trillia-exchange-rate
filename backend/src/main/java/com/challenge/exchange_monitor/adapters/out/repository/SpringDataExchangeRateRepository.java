package com.challenge.exchange_monitor.adapters.out.repository;

import com.challenge.exchange_monitor.adapters.out.repository.entity.ExchangeRateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataExchangeRateRepository extends JpaRepository<ExchangeRateEntity, UUID> {

    Optional<ExchangeRateEntity> findFirstByOrderByFetchedAtDesc();

    List<ExchangeRateEntity> findByFetchedAtBetweenOrderByFetchedAtDesc(Instant start, Instant end);
}