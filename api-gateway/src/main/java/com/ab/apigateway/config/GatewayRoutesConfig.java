package com.ab.apigateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRoutesConfig {

    @Value("${services.auth-service.url}")
    private String authServiceUrl;

    @Value("${services.order-service.url}")
    private String orderServiceUrl;

    @Value("${services.trading-engine.url}")
    private String tradingEngineUrl;

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {

        return builder.routes()
                .route("auth-service", r -> r
                        .path("/api/auth/**", "/.well-known/jwks.json")
                        .uri(authServiceUrl))

                .route("order-service", r -> r
                        .path("/api/orders/**", "/api/trades/**")
                        .uri(orderServiceUrl))

                .route("order-service-websocket", r -> r
                        .path("/ws-orderbook/**")
                        .filters(f -> f.dedupeResponseHeader("Access-Control-Allow-Origin", "RETAIN_UNIQUE")
                                .dedupeResponseHeader("Access-Control-Allow-Credentials", "RETAIN_UNIQUE"))
                        .uri(orderServiceUrl))

                .route("trading-engine-health", r -> r
                        .path("/ping")
                        .uri(tradingEngineUrl))
                .build();
    }
}
