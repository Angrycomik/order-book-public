package com.ab.orderservice.kafka;

import com.ab.orderservice.service.OrderService;
import com.ab.shared.model.dto.event.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class TradeReportConsumer {
    private final OrderService orderService;
    private final SimpMessagingTemplate messagingTemplate;
    private static final Logger log = LoggerFactory.getLogger(TradeReportConsumer.class);


    public TradeReportConsumer(OrderService orderService, SimpMessagingTemplate messagingTemplate) {
        this.orderService = orderService;
        this.messagingTemplate = messagingTemplate;
    }

    @KafkaListener(topics = "${spring.kafka.topic.results}", groupId = "order-service-group")
    public void consume(OrderEvent event) {
        log.info("Received result for order: {}", event.getOrder());

        orderService.updateOrder(event);

        messagingTemplate.convertAndSend("/topic/orders/" + event.getOrder().userId(), event);
    }
}