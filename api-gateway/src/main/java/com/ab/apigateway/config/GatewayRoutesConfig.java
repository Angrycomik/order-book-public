package com.ab.apigateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRoutesConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("auth-service", r -> r
                        .path("/api/auth/**", "/.well-known/jwks.json")
                        .uri("http://auth-service:8082"))

                .route("order-service", r -> r
                        .path("/api/orders/**", "/api/trades/**")
                        .uri("http://order-service:8083"))

                .route("order-service-websocket", r -> r
                        .path("/ws-orderbook/**")
                        .uri("ws://order-service:8083"))

                .route("trading-engine-health", r -> r
                        .path("/ping")
                        .uri("http://trading-engine:8084"))
                .build();
    }
}
