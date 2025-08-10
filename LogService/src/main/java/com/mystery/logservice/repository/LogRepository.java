package com.mystery.logservice.repository;

import com.mystery.logservice.model.LogEntry;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

import java.time.Instant;

public interface LogRepository extends ReactiveMongoRepository<LogEntry, String> {

    Flux<LogEntry> findByService(String service, Pageable pageable);

    Flux<LogEntry> findByServiceAndTimestampBetween(String service,
                                                    Instant start,
                                                    Instant end,
                                                    Pageable pageable);

    Flux<LogEntry> findByTraceId(String traceId);
}