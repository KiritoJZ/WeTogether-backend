package com.mystery.apigateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * JWT 统一鉴权过滤器
 * 校验失败时抛出 ResponseStatusException，由 GlobalGatewayExceptionHandler 统一处理
 */
@Component
public class JwtAuthFilter implements GatewayFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthFilter.class);

    @Value("${jwt.secret}")
    private String secret;

    // 不需要校验的路径
    private static final List<String> EXCLUDED_PATHS = Arrays.asList(
            "/api/user",
            "/api/auth"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        logger.debug("Request path: {}", path);

        // 白名单直接放行
        if (EXCLUDED_PATHS.stream().anyMatch(path::startsWith)) {
            return chain.filter(exchange);
        }

        // 检查 Authorization 头
        String authHeader = request.getHeaders().getFirst("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "缺少或格式错误的Authorization头"));
        }

        String token = authHeader.substring(7);

        // 校验 token 有效性
        if (!validate(token)) {
            return Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "无效或过期Token"));
        }

        // 提取 userId 并透传给下游
        String userId = extractUserId(token);
        if (userId == null) {
            return Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token中缺少用户ID"));
        }

        ServerHttpRequest mutated = request.mutate()
                .header("X-User-Id", userId)
                .build();
        return chain.filter(exchange.mutate().request(mutated).build());
    }

    /* ---------- 工具方法 ---------- */

    private boolean validate(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            logger.warn("Token 校验失败: {}", e.getMessage());
            return false;
        }
    }

    private String extractUserId(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return claims.getSubject();
        } catch (Exception e) {
            logger.warn("解析 userId 失败: {}", e.getMessage());
            return null;
        }
    }

    @Override
    public int getOrder() {
        return -1; // 最高优先级
    }
}