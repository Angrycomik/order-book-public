package com.ab.tradingengine.kafka;

import com.ab.shared.model.dto.response.OrderBookView;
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
public class OrderBookStateProducer {
    private static final Logger log = LoggerFactory.getLogger(OrderBookStateProducer.class);

    private final NewTopic topic;
    private final KafkaTemplate<String, OrderBookView> kafkaTemplate;

    public OrderBookStateProducer(@Qualifier("updatesTopic") NewTopic topic,
                                  KafkaTemplate<String, OrderBookView> kafkaTemplate) {
        this.topic = topic;
        this.kafkaTemplate = kafkaTemplate;
    }

    public void send(OrderBookView orderBookView) {
        log.info("Order Book View sent => {}", orderBookView);
        Message<OrderBookView> message = MessageBuilder
                .withPayload(orderBookView)
                .setHeader(KafkaHeaders.TOPIC, topic.name())
                .setHeader(KafkaHeaders.KEY, orderBookView.getInstrument())
                .build();

        kafkaTemplate.send(message);
    }
}
