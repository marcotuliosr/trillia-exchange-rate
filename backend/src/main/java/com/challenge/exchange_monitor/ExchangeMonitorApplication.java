package com.challenge.exchange_monitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableFeignClients
public class ExchangeMonitorApplication {

	public static void main(String[] args) {
		SpringApplication.run(ExchangeMonitorApplication.class, args);
	}

}
