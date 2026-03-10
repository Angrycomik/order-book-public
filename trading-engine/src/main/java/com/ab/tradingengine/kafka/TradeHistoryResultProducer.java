package com.ab.tradingengine.kafka;

import com.ab.shared.model.domain.TradeRecord;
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
public class TradeHistoryResultProducer {
    private static final Logger log = LoggerFactory.getLogger(TradeHistoryResultProducer.class);

    private final NewTopic topic;
    private final KafkaTemplate<String, TradeRecord> kafkaTemplate;

    public TradeHistoryResultProducer(@Qualifier("tradeHistoryTopic") NewTopic topic,
                               KafkaTemplate<String, TradeRecord> kafkaTemplate) {
        this.topic = topic;
        this.kafkaTemplate = kafkaTemplate;
    }

    public void send(TradeRecord trade) {
        log.info("Trade History Record sent => {}", trade);

        Message<TradeRecord> message = MessageBuilder
                .withPayload(trade)
                .setHeader(KafkaHeaders.TOPIC, topic.name())
                .build();

        kafkaTemplate.send(message);
    }
}
