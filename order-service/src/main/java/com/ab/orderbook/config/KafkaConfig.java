package com.ab.orderbook.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {
    @Value("${spring.kafka.topic.name}")
    private String orderTopic;

    @Value("${app.kafka.topic.trade-history:trade_history}")
    private String tradeHistoryTopic;

    @Bean
    public NewTopic orderTopic(){
        return TopicBuilder.name(orderTopic).build();
    }

    @Bean
    public NewTopic tradeHistoryTopic(){
        return TopicBuilder.name(tradeHistoryTopic).build();
    }
}