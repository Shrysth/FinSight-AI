package com.shrysth.finsight.api_gateway.filters;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Component
public class JwtAuthGatewayFilter implements GlobalFilter, Ordered {

    private final WebClient.Builder webClientBuilder;

    private static final List<String> PUBLIC_PATHS = List.of(
            "/api/users/register",
            "/api/users/login",
            "/api/users/validate",
            "/api/v1/finance/tax/simulate"
    );

    public JwtAuthGatewayFilter(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        // Always strip any client-supplied X-User-Id header to prevent header spoofing
        ServerHttpRequest sanitizedRequest = exchange.getRequest().mutate()
                .headers(headers -> headers.remove("X-User-Id"))
                .build();

        if (isPublicPath(path)) {
            return chain.filter(exchange.mutate().request(sanitizedRequest).build());
        }

        String authHeader = sanitizedRequest.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return unauthorized(exchange);
        }

        // Validate token (signature, expiry, and jti revocation) against user-auth-service via Eureka
        return webClientBuilder.build()
                .get()
                .uri("http://user-auth-service/api/users/validate")
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                .flatMap(response -> {
                    Boolean isValid = (Boolean) response.get("valid");
                    Object userIdObj = response.get("userId");

                    if (Boolean.TRUE.equals(isValid) && userIdObj != null) {
                        ServerHttpRequest mutatedRequest = sanitizedRequest.mutate()
                                .header("X-User-Id", String.valueOf(userIdObj))
                                .build();
                        return chain.filter(exchange.mutate().request(mutatedRequest).build());
                    }
                    return unauthorized(exchange);
                })
                .onErrorResume(ex -> unauthorized(exchange));
    }

    private boolean isPublicPath(String path) {
        return PUBLIC_PATHS.stream().anyMatch(path::startsWith);
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return -1;
    }
}