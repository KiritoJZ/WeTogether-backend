package com.mystery.logservice.consumer;

import com.mystery.logservice.model.LogEntry;
import com.mystery.logservice.repository.LogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DuplicateKeyException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.List;
import java.util.function.Consumer;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class LogConsumer {

    private final LogRepository repo;
    private final RabbitTemplate rabbitTemplate;

    @Bean
    public Consumer<Flux<LogEntry>> logSink() {
        return flux -> flux
                .groupBy(e -> switch (e.getLevel() == null ? "" : e.getLevel().toUpperCase()) {
                    case "ERROR" -> "ERROR";
                    case "INFO"  -> "INFO";
                    default      -> "DROP";
                })
                .flatMap(group -> switch (group.key()) {
                    case "ERROR" -> group
                            .onBackpressureBuffer(Integer.MAX_VALUE)
                            .doOnNext(e -> log.error("ERROR log: {}", e))
                            .bufferTimeout(1_000, Duration.ofMillis(100))
                            .flatMap(this::persistBatch);

                    case "INFO" -> group
                            .onBackpressureDrop()
                            .doOnNext(e -> log.info("Sample INFO log: {}", e))
                            .bufferTimeout(1_000, Duration.ofMillis(100))
                            .flatMap(this::persistBatch);

                    default -> Flux.empty(); // 其他级别直接丢弃
                })
                .subscribe();
    }

    /* 公共持久化逻辑，避免 12 行重复 */
    private Mono<Void> persistBatch(List<LogEntry> batch) {
        return repo.saveAll(batch)
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(1)))
                .onErrorResume(DuplicateKeyException.class,
                        ex -> { log.warn("Duplicate traceId ignored, batchSize={}", batch.size()); return Mono.empty(); })
                .onErrorResume(ex -> {
                    log.error("Batch persist failed, send to DLQ", ex);
                    return Mono.fromRunnable(() -> rabbitTemplate.convertAndSend("log.dlx", "log.dlq", batch));
                })
                .then();
    }
}