package com.ab.tradingengine.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Value("${spring.kafka.topic.results:order_results}")
    private String resultsTopic;

    @Value("${spring.kafka.topic.orderbook-updates:orderbook_updates}")
    private String updatesTopic;

    @Value("${spring.kafka.topic.trade-history:trade_history}")
    private String tradeHistoryTopic;

    @Bean
    public NewTopic resultsTopic(){
        return TopicBuilder.name(resultsTopic).build();
    }

    @Bean
    public NewTopic updatesTopic(){
        return TopicBuilder.name(updatesTopic).build();
    }

    @Bean
    public NewTopic tradeHistoryTopic(){
        return TopicBuilder.name(tradeHistoryTopic).build();
    }


}