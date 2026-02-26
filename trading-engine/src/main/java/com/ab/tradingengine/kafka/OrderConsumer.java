package com.ab.tradingengine.kafka;

import com.ab.shared.model.OrderRecord;
import com.ab.shared.model.dto.OrderEvent;
import com.ab.shared.model.enums.OrderStatus;
import com.ab.tradingengine.service.SORTService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderConsumer {

    private final SORTService sortService;
    private final OrderResultProducer orderResultProducer;
    private final Logger LOGGER = LoggerFactory.getLogger(OrderConsumer.class);

    OrderConsumer(SORTService sortService, OrderResultProducer orderResultProducer) {
        this.sortService = sortService;
        this.orderResultProducer = orderResultProducer;
    }

    @KafkaListener(topics = {"${spring.kafka.topic.name}"}, groupId = "stock")
    public void consume(OrderEvent orderEvent){
        LOGGER.info(String.format("Order Event received in Trading Engine => %s", orderEvent.toString()));

        OrderRecord initialOrder = orderEvent.getOrder();
        OrderRecord processedOrder = sortService.executeTrade(initialOrder);

        if (processedOrder.quantity() == 0) {
            orderEvent.setOrderStatus(OrderStatus.FILLED);
            orderEvent.setMessage("Trade fully executed");
        } else if (processedOrder.quantity() < initialOrder.quantity()) {
            orderEvent.setOrderStatus(OrderStatus.PARTIALLY_FILLED);
            orderEvent.setMessage("Trade partially executed");
        } else {
            orderEvent.setOrderStatus(OrderStatus.PENDING);
            orderEvent.setMessage("Added to order book");
        }

        orderResultProducer.sendResult(orderEvent);
    }
}