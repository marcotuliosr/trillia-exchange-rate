package com.challenge.exchange_monitor.application.usecases;

import com.challenge.exchange_monitor.core.domain.ExchangeRate;
import com.challenge.exchange_monitor.core.ports.out.ExchangeRatePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetExchangeRateUseCaseTest {

    @Mock
    private ExchangeRatePort repository;

    @InjectMocks
    private GetExchangeRateUseCase useCase;

    private ExchangeRate cotacaoFake;

    @BeforeEach
    void setUp() {
        cotacaoFake = new ExchangeRate(
                UUID.randomUUID(),
                "USD-BRL",
                new BigDecimal("5.1234"),
                Instant.now()
        );
    }

    @Test
    void deveRetornarCotacaoMaisRecente() {
        when(repository.findLatest()).thenReturn(Optional.of(cotacaoFake));

        Optional<ExchangeRate> resultado = useCase.getLatest();

        assertThat(resultado).isPresent();
        assertThat(resultado.get().rate()).isEqualByComparingTo("5.1234");
        assertThat(resultado.get().currencyPair()).isEqualTo("USD-BRL");
    }

    @Test
    void deveRetornarVazioQuandoNaoHaCotacao() {
        when(repository.findLatest()).thenReturn(Optional.empty());

        Optional<ExchangeRate> resultado = useCase.getLatest();

        assertThat(resultado).isEmpty();
    }

    @Test
    void deveRetornarHistoricoNoPeriodo() {
        when(repository.findByPeriod(any(), any())).thenReturn(List.of(cotacaoFake));

        List<ExchangeRate> resultado = useCase.getHistory(
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 5, 31)
        );

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).rate()).isEqualByComparingTo("5.1234");
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoHaHistorico() {
        when(repository.findByPeriod(any(), any())).thenReturn(List.of());

        List<ExchangeRate> resultado = useCase.getHistory(
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 5, 31)
        );

        assertThat(resultado).isEmpty();
    }
}