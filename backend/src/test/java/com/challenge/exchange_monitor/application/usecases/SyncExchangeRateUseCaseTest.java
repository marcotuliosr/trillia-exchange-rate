package com.challenge.exchange_monitor.application.usecases;

import com.challenge.exchange_monitor.core.domain.ExchangeRate;
import com.challenge.exchange_monitor.core.ports.out.ExchangeRatePort;
import com.challenge.exchange_monitor.core.ports.out.FetchExternalRatePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SyncExchangeRateUseCaseTest {

    @Mock
    private FetchExternalRatePort fetchPort;

    @Mock
    private ExchangeRatePort repositoryPort;

    @InjectMocks
    private SyncExchangeRateUseCase useCase;

    @Test
    void deveBuscarCotacaoESalvarNoBanco() {
        when(fetchPort.fetchCurrentRate()).thenReturn(new BigDecimal("5.1234"));

        useCase.execute();

        ArgumentCaptor<ExchangeRate> captor = ArgumentCaptor.forClass(ExchangeRate.class);
        verify(repositoryPort).save(captor.capture());

        ExchangeRate salvo = captor.getValue();
        assertThat(salvo.currencyPair()).isEqualTo("USD-BRL");
        assertThat(salvo.rate()).isEqualByComparingTo("5.1234");
        assertThat(salvo.fetchedAt()).isNotNull();
    }

    @Test
    void deveChamarFetchPortUmaVez() {
        when(fetchPort.fetchCurrentRate()).thenReturn(new BigDecimal("5.1234"));

        useCase.execute();

        verify(fetchPort, times(1)).fetchCurrentRate();
    }

    @Test
    void deveChamarRepositoryUmaVez() {
        when(fetchPort.fetchCurrentRate()).thenReturn(new BigDecimal("5.1234"));

        useCase.execute();

        verify(repositoryPort, times(1)).save(any());
    }

    @Test
    void devePropagaExcecaoQuandoApiExternaFalha() {
        when(fetchPort.fetchCurrentRate()).thenThrow(new RuntimeException("API indisponível"));

        assertThatThrownBy(() -> useCase.execute())
                .isInstanceOf(RuntimeException.class)
                .hasMessage("API indisponível");

        verify(repositoryPort, never()).save(any());
    }
}
