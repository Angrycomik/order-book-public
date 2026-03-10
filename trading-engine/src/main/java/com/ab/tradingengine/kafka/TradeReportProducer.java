package com.ab.tradingengine.kafka;

import com.ab.shared.model.dto.event.OrderEvent;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Qualifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

@Service
public class TradeReportProducer {
    private static final Logger log = LoggerFactory.getLogger(TradeReportProducer.class);

    private final NewTopic resultsTopic;
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public TradeReportProducer(@Qualifier("resultsTopic") NewTopic resultsTopic,
                               KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.resultsTopic = resultsTopic;
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendResult(OrderEvent orderEvent) {
        log.info("Trade Report sent => {}", orderEvent);

        Message<OrderEvent> message = MessageBuilder
                .withPayload(orderEvent)
                .setHeader(KafkaHeaders.TOPIC, resultsTopic.name())
                .setHeader(KafkaHeaders.KEY, orderEvent.getOrder().instrument())
                .build();

        kafkaTemplate.send(message);
    }
}