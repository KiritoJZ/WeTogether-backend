package com.mystery.logservice.controller;

import com.mystery.logservice.model.LogEntry;
import com.mystery.logservice.repository.LogRepository;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.time.Instant;

@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
@Validated
public class LogController {

    private final LogRepository repository;

    @GetMapping("/{service}")
    public Flux<LogEntry> byService(
            @PathVariable String service,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "50") @Min(1) int size) {
        return repository.findByService(service, PageRequest.of(page, size));
    }

    @GetMapping("/{service}/between")
    public Flux<LogEntry> byServiceAndTimeRange(
            @PathVariable String service,
            @RequestParam Instant from,
            @RequestParam Instant to,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "50") @Min(1) int size) {
        return repository.findByServiceAndTimestampBetween(
                service, from, to, PageRequest.of(page, size));
    }

    @GetMapping("/trace/{traceId}")
    public Flux<LogEntry> byTraceId(@PathVariable String traceId) {
        return repository.findByTraceId(traceId);
    }
}