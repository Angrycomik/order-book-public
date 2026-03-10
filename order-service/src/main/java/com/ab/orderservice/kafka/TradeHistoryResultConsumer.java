package com.ab.orderservice.kafka;

import com.ab.orderservice.service.TradeHistoryService;
import com.ab.shared.model.domain.TradeRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class TradeHistoryResultConsumer {
    private static final Logger log = LoggerFactory.getLogger(TradeHistoryResultConsumer.class);

    private final TradeHistoryService tradeHistoryService;
    private final SimpMessagingTemplate messagingTemplate;

    public TradeHistoryResultConsumer(TradeHistoryService tradeHistoryService,
                                      SimpMessagingTemplate messagingTemplate) {
        this.tradeHistoryService = tradeHistoryService;
        this.messagingTemplate = messagingTemplate;
    }

    @KafkaListener(topics = "${spring.kafka.topic.trade-history}", groupId = "trade-history-group")
    public void consume(TradeRecord record) {
        log.info("Trade History Record received => {}", record);

        tradeHistoryService.processAndSaveTrade(record);

        messagingTemplate.convertAndSend("/topic/trades/" + record.instrument(), record);
    }
}