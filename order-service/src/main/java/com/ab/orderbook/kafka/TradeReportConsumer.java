package com.ab.orderbook.kafka;

import com.ab.orderbook.repository.OrderRepository;
import com.ab.shared.model.dto.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class TradeReportConsumer {
    private final OrderRepository orderRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final Logger LOGGER = LoggerFactory.getLogger(TradeReportConsumer.class);


    public TradeReportConsumer(OrderRepository orderRepository, SimpMessagingTemplate messagingTemplate) {
        this.orderRepository = orderRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @KafkaListener(topics = "${spring.kafka.topic.results}", groupId = "order-service-group")
    public void consumeResult(OrderEvent event) {
        LOGGER.info("Received result for order: {}", event.getOrder());

        orderRepository.findById(event.getOrder().orderId()).ifPresent(order -> {
            order.setOrderStatus(event.getOrderStatus());

            orderRepository.save(order);

            LOGGER.info("Order {} status updated to {}", order.getId(), order.getOrderStatus());

            messagingTemplate.convertAndSend("/topic/orders/" + order.getUser().getId(), event);
        });
    }
}