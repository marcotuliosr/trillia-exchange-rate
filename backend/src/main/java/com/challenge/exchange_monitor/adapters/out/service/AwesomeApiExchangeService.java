package com.challenge.exchange_monitor.adapters.out.service;

import com.challenge.exchange_monitor.adapters.out.client.AwesomeApiFeignClient;
import com.challenge.exchange_monitor.adapters.out.shared.model.AwesomeApiResponse;
import com.challenge.exchange_monitor.core.ports.out.FetchExternalRatePort;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class AwesomeApiExchangeService implements FetchExternalRatePort {

    private final AwesomeApiFeignClient feignClient;

    public AwesomeApiExchangeService(AwesomeApiFeignClient feignClient) {
        this.feignClient = feignClient;
    }

    @Override
    public BigDecimal fetchCurrentRate() {
        try {
            AwesomeApiResponse response = feignClient.getUsdBrlRate();

            if (response != null && response.usdbrl() != null) {
                return new BigDecimal(response.usdbrl().bid());
            }
            throw new RuntimeException("Resposta da API externa veio vazia.");

        } catch (Exception e) {
            throw new RuntimeException("Falha ao obter cotação via Feign: " + e.getMessage(), e);
        }
    }
}