package com.mystery.registerservice.dto;

import java.time.Instant;

public record LogEvent(
        String level,
        String service,
        String traceId,
        String message,
        Instant timestamp
) {}