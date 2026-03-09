package com.ab.apigateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpCookie;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthenticationToken;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.ServerAuthenticationConverter;
import reactor.core.publisher.Mono;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityFilterChain(ServerHttpSecurity http) {
        final String[] SWAGGER_PATHS = {
                "/swagger-ui.html",
                "/v3/api-docs/**",
                "/swagger-ui/**",
                "/webjars/swagger-ui/**",
                "/api/*/swagger-ui/**",
                "/api/*/v3/api-docs/**"
        };

        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .cors(Customizer.withDefaults())
                .authorizeExchange(auth -> auth
                        .pathMatchers("/api/auth/login", "/api/auth/register", "/api/auth/logout", "/actuator/**", "/.well-known/jwks.json").permitAll()
                        .pathMatchers("/h2-console/**").permitAll()
                        .pathMatchers(SWAGGER_PATHS).permitAll()
                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .bearerTokenConverter(bearerTokenConverter())
                        .jwt(jwt -> {})
                )
                .build();
    }

    private ServerAuthenticationConverter bearerTokenConverter() {
        return exchange -> {
            String path = exchange.getRequest().getURI().getPath();

            if (path.contains("/api/auth/login") ||
                    path.contains("/api/auth/register") ||
                    path.contains("/api/auth/logout")) {
                return Mono.empty();
            }

            String token = null;
            String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                token = authHeader.substring(7);
            }

            if (token == null) {
                HttpCookie cookie = exchange.getRequest().getCookies().getFirst("jwt");
                if (cookie != null) {
                    token = cookie.getValue();
                }
            }

            if (token != null) {
                return Mono.just(new BearerTokenAuthenticationToken(token));
            }
            return Mono.empty();
        };
    }
}

