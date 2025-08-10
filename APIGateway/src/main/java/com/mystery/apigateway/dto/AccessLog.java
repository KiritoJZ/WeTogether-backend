package com.mystery.apigateway.dto;

import lombok.*;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccessLog {
    private String traceId;
    private String method;
    private String path;
    private int status;
    private long cost;
    private Instant timestamp;
}