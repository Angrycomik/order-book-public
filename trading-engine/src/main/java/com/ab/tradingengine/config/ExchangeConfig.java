package com.ab.tradingengine.config;

import com.ab.shared.model.OrderRecord;
import com.ab.shared.model.enums.OrderType;
import com.ab.tradingengine.model.Exchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ExchangeConfig {

    @Bean
    public Exchange xtb() {
        Exchange exchange = new Exchange("XTB");
        exchange.getOrderBook("AAA").add(new OrderRecord(
                100L, 2L, "AAA", 90, 10, OrderType.SELL));
        return exchange;
    }

    @Bean
    public Exchange degiro() {
        Exchange exchange = new Exchange("DEGIRO");
        exchange.getOrderBook("AAA").add(new OrderRecord(
                200L, 1L, "AAA", 100, 5, OrderType.SELL));
        return exchange;
    }
}