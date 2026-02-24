package com.ab.tradingengine.kafka;

import com.ab.shared.model.dto.OrderEvent;
import com.ab.tradingengine.service.TradingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderConsumer {

    private final TradingService tradingService;
    private final Logger LOGGER = LoggerFactory.getLogger(OrderConsumer.class);

    OrderConsumer(final TradingService tradingService) {
        this.tradingService = tradingService;
    }
    @KafkaListener(topics = {"${spring.kafka.topic.name}"}, groupId = "stock")
    public void consume(OrderEvent orderEvent){
        LOGGER.info(String.format("Order Event received in Trading Engine => %s", orderEvent.toString()));
    }
}