package com.mystery.apigateway.config;

import com.mystery.apigateway.filter.JwtAuthFilter;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import reactor.core.publisher.Mono;

import java.util.Optional;

@Configuration
public class GatewayConfig {

    // ✅ 构造器注入
    private final JwtAuthFilter jwtAuthFilter;

    public GatewayConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    /* ========== Redis 限流器 ========== */
    @Bean
    public RedisRateLimiter redisRateLimiter() {
        return new RedisRateLimiter(10, 20, 1);
    }

    /* ========== 安全 KeyResolver：避免 NPE ========== */
    @Bean
    public KeyResolver ipKeyResolver() {
        return exchange -> {
            String ip = Optional.ofNullable(exchange.getRequest().getRemoteAddress())
                    .map(addr -> addr.getAddress().getHostAddress())
                    .orElse("unknown");     // 拿不到 IP 就按 "unknown" 限流
            return Mono.just(ip);
        };
    }

    /* ========== 路由配置 ========== */
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder,
                                           RedisRateLimiter redisRateLimiter,
                                           KeyResolver ipKeyResolver) {
        return builder.routes()
                .route("register_route", r -> r.path("/api/user")
                        .uri("http://localhost:8081"))
                .route("login_start_route", r -> r.path("/api/auth")
                        .uri("http://localhost:8082"))
                .route("schedule_route", r -> r.path("/api/user/dailySchedule/**")
                        .filters(f -> f
                                .filter(jwtAuthFilter)
                                .requestRateLimiter(cfg -> cfg
                                        .setRateLimiter(redisRateLimiter)
                                        .setKeyResolver(ipKeyResolver))
                                .circuitBreaker(cb -> cb
                                        .setName("scheduleService")
                                        .setFallbackUri("forward:/fallback")))
                        .uri("http://localhost:8083"))
                .route("friend_route",r -> r.path("/api/friend/**")
                        .filters(f -> f
                                .filter(jwtAuthFilter)
                                .requestRateLimiter(cfg -> cfg
                                        .setRateLimiter(redisRateLimiter)
                                        .setKeyResolver(ipKeyResolver))
                                .circuitBreaker(cb -> cb
                                        .setName("friendService")
                                        .setFallbackUri("forward:/fallback")))
                        .uri("http://localhost:8084"))
                .build();
    }

    /* ========== 跨域配置 ========== */
    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOriginPattern("*");
        config.addAllowedHeader("*");
        config.addAllowedMethod("*");
        config.addExposedHeader("*");
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsWebFilter(source);
    }
}