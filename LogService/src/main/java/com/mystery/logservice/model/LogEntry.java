package com.mystery.logservice.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@Document(collection = "logs")
@CompoundIndex(name = "svc_ts_idx", def = "{'service': 1, 'timestamp': -1}")
@CompoundIndex(name = "trace_idx", def = "{'traceId': 1}")
public class LogEntry {
    @Id
    private String id;

    @NotBlank
    private String level;

    @NotBlank
    private String service;

    @Indexed
    private String traceId;

    @NotBlank
    private String message;

    private Instant timestamp = Instant.now();
}