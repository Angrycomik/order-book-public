package com.ab.orderservice.kafka;

import com.ab.orderservice.service.OrderBookBroadcastService;
import com.ab.shared.model.dto.response.OrderBookView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderBookStateConsumer {
    private static final Logger log = LoggerFactory.getLogger(OrderBookStateConsumer.class);

    private final OrderBookBroadcastService broadcastService;

    public OrderBookStateConsumer(OrderBookBroadcastService broadcastService) {
        this.broadcastService = broadcastService;
    }

    @KafkaListener(topics = "${spring.kafka.topic.orderbook:orderbook_updates}", groupId = "orderbook-view-sync")
    public void consume(OrderBookView orderBookView) {
        log.info("Order Book View received => {}", orderBookView);
        broadcastService.broadcast(orderBookView);
    }
}
