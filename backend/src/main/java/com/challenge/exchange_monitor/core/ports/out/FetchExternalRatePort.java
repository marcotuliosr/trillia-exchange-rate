package com.challenge.exchange_monitor.core.ports.out;

import java.math.BigDecimal;

public interface FetchExternalRatePort {

    BigDecimal fetchCurrentRate();
}