package com.challenge.exchange_monitor.adapters.in.web;

import com.challenge.exchange_monitor.adapters.in.web.converter.ExchangeRateMapper;
import com.challenge.exchange_monitor.adapters.in.web.response.ExchangeRateResponse;
import com.challenge.exchange_monitor.application.usecases.GetExchangeRateUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/rates")
@CrossOrigin(origins = "*")
@Tag(name = "Exchange Rates", description = "Consulta de cotações USD/BRL coletadas pelo scheduler")
public class ExchangeRateController {

    private final GetExchangeRateUseCase getExchangeRateUseCase;

    public ExchangeRateController(GetExchangeRateUseCase getExchangeRateUseCase) {
        this.getExchangeRateUseCase = getExchangeRateUseCase;
    }

    @Operation(summary = "Cotação mais recente", description = "Retorna o último registro USD/BRL capturado pelo scheduler")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cotação encontrada",
            content = @Content(schema = @Schema(implementation = ExchangeRateResponse.class))),
        @ApiResponse(responseCode = "404", description = "Nenhuma cotação coletada ainda", content = @Content)
    })
    @GetMapping("/latest")
    public ResponseEntity<ExchangeRateResponse> getLatest() {
        return getExchangeRateUseCase.getLatest()
                .map(ExchangeRateMapper::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Histórico de cotações", description = "Retorna cotações do período especificado. Datas interpretadas no fuso America/Sao_Paulo (BRT)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de cotações do período",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = ExchangeRateResponse.class)))),
        @ApiResponse(responseCode = "400", description = "Formato de data inválido ou parâmetros ausentes", content = @Content)
    })
    @GetMapping("/history")
    public ResponseEntity<List<ExchangeRateResponse>> getHistory(
            @Parameter(description = "Data inicial no formato YYYY-MM-DD", example = "2026-05-01") @RequestParam("start_date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "Data final no formato YYYY-MM-DD", example = "2026-05-31") @RequestParam("end_date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<ExchangeRateResponse> history = getExchangeRateUseCase
                .getHistory(startDate, endDate)
                .stream()
                .map(ExchangeRateMapper::toResponse)
                .toList();

        return ResponseEntity.ok(history);
    }

}