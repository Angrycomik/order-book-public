package com.ab.tradingengine.cucumber;

import com.ab.tradingengine.model.Exchange;
import com.ab.tradingengine.kafka.TradeHistoryResultProducer;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.util.List;

@TestConfiguration
public class TestConfig {

    @Bean
    @Primary
    public List<Exchange> testExchanges() {
        return List.of(new Exchange("XTB"), new Exchange("DEGIRO"));
    }

    @Bean
    @Primary
    public TradeHistoryResultProducer mockProducer() {
        return Mockito.mock(TradeHistoryResultProducer.class);
    }
}