package com.challenge.exchange_monitor.adapters.out.shared.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AwesomeApiResponse(
        @JsonProperty("USDBRL")
        USDBRL usdbrl
) {
    public record USDBRL(String bid) {
    }
}