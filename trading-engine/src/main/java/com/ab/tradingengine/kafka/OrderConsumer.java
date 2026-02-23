package com.ab.tradingengine.kafka;

import com.ab.shared.model.dto.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderConsumer {
    private static final Logger LOGGER = LoggerFactory.getLogger(OrderConsumer.class);

    @KafkaListener(topics = {"${spring.kafka.topic.name}"}, groupId = "stock")
    public void consume(OrderEvent orderEvent){
        LOGGER.info(String.format("Order Event received in Trading Engine => %s", orderEvent.toString()));
    }
}