package com.challenge.exchange_monitor.adapters.out.client;

import com.challenge.exchange_monitor.adapters.out.shared.model.AwesomeApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "awesomeApi", url = "${awesome-api.base-url}")
public interface AwesomeApiFeignClient {

    @GetMapping("/json/last/USD-BRL")
    AwesomeApiResponse getUsdBrlRate();
}