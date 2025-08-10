package com.mystery.apigateway.filter;

import com.mystery.apigateway.dto.AccessLog;
import com.mystery.apigateway.service.AccessLogProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Instant;
import java.util.UUID;

@Component
public class GlobalLogFilter implements GlobalFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(GlobalLogFilter.class);
    private final AccessLogProducer producer;

    public GlobalLogFilter(AccessLogProducer producer) {
        this.producer = producer;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long start = System.currentTimeMillis();
        ServerHttpRequest request = exchange.getRequest();
        String traceId = UUID.randomUUID().toString();

        // 透传 traceId
        ServerHttpRequest mutatedRequest = request.mutate()
                .header("X-Trace-Id", traceId)
                .build();

        return chain.filter(exchange.mutate().request(mutatedRequest).build())
                // 业务响应完成后异步记录日志
                .then(Mono.defer(() -> Mono.fromRunnable(() -> {
                            long cost = System.currentTimeMillis() - start;
                            AccessLog log = AccessLog.builder()
                                    .traceId(traceId)
                                    .method(request.getMethod().name())
                                    .path(request.getURI().getPath())
                                    .status(exchange.getResponse().getStatusCode() != null
                                            ? exchange.getResponse().getStatusCode().value()
                                            : 500)
                                    .cost(cost)
                                    .timestamp(Instant.now())
                                    .build();
                            producer.send(log);
                        })
                        // 独立线程池，不阻塞 Netty 线程
                        .subscribeOn(Schedulers.boundedElastic())
                        // 转为 Mono<Void> 满足接口
                        .then()));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}