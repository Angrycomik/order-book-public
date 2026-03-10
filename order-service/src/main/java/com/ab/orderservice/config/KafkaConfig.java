package com.ab.orderservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {
    @Value("${app.kafka.topic.order-placement:order_placement}")
    private String orderPlacementTopic;

    @Value("${app.kafka.topic.trade-history:trade_history}")
    private String tradeHistoryTopic;

    @Bean
    public NewTopic orderPlacementTopic(){
        return TopicBuilder.name(orderPlacementTopic).build();
    }

    @Bean
    public NewTopic tradeHistoryTopic(){
        return TopicBuilder.name(tradeHistoryTopic).build();
    }
}