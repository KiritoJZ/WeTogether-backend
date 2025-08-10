package com.mystery.logservice.dto;

import lombok.*;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccessLog {
    private String traceId;
    private String method;
    private String path;
    private int status;
    private long cost;
    private Instant timestamp;
}