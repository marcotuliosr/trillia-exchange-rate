package com.challenge.exchange_monitor.adapters.in.web.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Cotação USD/BRL")
public record ExchangeRateResponse(
        @Schema(description = "Identificador único da cotação", example = "123e4567-e89b-12d3-a456-426614174000")
        String id,

        @Schema(description = "Moeda de origem", example = "USD")
        String code,

        @Schema(description = "Moeda de destino", example = "BRL")
        String codein,

        @Schema(description = "Valor de venda (bid)", example = "5.0321")
        BigDecimal bid,

        @Schema(description = "Timestamp da coleta em UTC (ISO-8601)", example = "2026-05-31T05:00:00Z")
        Instant timestamp
) {
}