package com.ab.orderservice.kafka;

import com.ab.shared.model.dto.event.OrderEvent;
import org.apache.kafka.clients.admin.NewTopic;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

@Service
public class OrderPlacementProducer {
    private final NewTopic topic;
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;
    private static final Logger log = LoggerFactory.getLogger(OrderPlacementProducer.class);


    public OrderPlacementProducer(@Qualifier("orderPlacementTopic") NewTopic topic, KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.topic = topic;
        this.kafkaTemplate = kafkaTemplate;
    }


    public void send(OrderEvent orderEvent){
        log.info("Order Event sent => {}", orderEvent);

        Message<OrderEvent> message = MessageBuilder
                .withPayload(orderEvent)
                .setHeader(KafkaHeaders.TOPIC, topic.name())
                .setHeader(KafkaHeaders.KEY, orderEvent.getOrder().instrument())
                .build();

        kafkaTemplate.send(message);
    }
}