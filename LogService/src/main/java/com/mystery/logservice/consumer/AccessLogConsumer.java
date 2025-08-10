package com.mystery.logservice.consumer;

import com.mystery.logservice.dto.AccessLog;
import com.mystery.logservice.model.LogEntry;
import com.mystery.logservice.repository.LogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class AccessLogConsumer {

    private final LogRepository repository;

    @Bean
    public Consumer<Flux<AccessLog>> accessLogSink() {
        return flux -> flux
                .map(accessLog -> LogEntry.builder()
                        .level("INFO")
                        .service("APIGateway")
                        .traceId(accessLog.getTraceId())
                        .message(String.format("%s %s → %d in %d ms",
                                accessLog.getMethod(), accessLog.getPath(),
                                accessLog.getStatus(), accessLog.getCost()))
                        .timestamp(accessLog.getTimestamp())
                        .build())
                .bufferTimeout(500, Duration.ofMillis(200))
                .flatMap(batch -> repository.saveAll(batch)
                        .retryWhen(Retry.backoff(3, Duration.ofSeconds(1)))
                        .onErrorContinue((ex, item) ->
                                log.error("Save access log failed", ex)))
                .subscribe();
    }
}