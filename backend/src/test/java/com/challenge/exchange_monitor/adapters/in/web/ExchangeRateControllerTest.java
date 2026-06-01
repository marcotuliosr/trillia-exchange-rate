package com.challenge.exchange_monitor.adapters.in.web;

import com.challenge.exchange_monitor.application.usecases.GetExchangeRateUseCase;
import com.challenge.exchange_monitor.core.domain.ExchangeRate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ExchangeRateControllerTest {

    @Mock
    private GetExchangeRateUseCase getExchangeRateUseCase;

    @InjectMocks
    private ExchangeRateController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private ExchangeRate cotacaoFake() {
        return new ExchangeRate(
                UUID.fromString("123e4567-e89b-12d3-a456-426614174000"),
                "USD-BRL",
                new BigDecimal("5.1234"),
                Instant.parse("2026-05-31T05:00:00Z")
        );
    }

    @Test
    void getLatest_deveRetornar200ComCotacao() throws Exception {
        when(getExchangeRateUseCase.getLatest()).thenReturn(Optional.of(cotacaoFake()));

        mockMvc.perform(get("/rates/latest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("USD"))
                .andExpect(jsonPath("$.codein").value("BRL"))
                .andExpect(jsonPath("$.bid").value(5.1234));
    }

    @Test
    void getLatest_deveRetornar404QuandoNaoHaCotacao() throws Exception {
        when(getExchangeRateUseCase.getLatest()).thenReturn(Optional.empty());

        mockMvc.perform(get("/rates/latest"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getHistory_deveRetornar200ComListaDeCotacoes() throws Exception {
        when(getExchangeRateUseCase.getHistory(any(), any())).thenReturn(List.of(cotacaoFake()));

        mockMvc.perform(get("/rates/history")
                        .param("start_date", "2026-05-01")
                        .param("end_date", "2026-05-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("USD"))
                .andExpect(jsonPath("$[0].bid").value(5.1234));
    }

    @Test
    void getHistory_deveRetornar400QuandoDataInvalida() throws Exception {
        mockMvc.perform(get("/rates/history")
                        .param("start_date", "data-invalida")
                        .param("end_date", "2026-05-31"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getHistory_deveRetornar200ComListaVazia() throws Exception {
        when(getExchangeRateUseCase.getHistory(any(), any())).thenReturn(List.of());

        mockMvc.perform(get("/rates/history")
                        .param("start_date", "2026-05-01")
                        .param("end_date", "2026-05-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }
}
