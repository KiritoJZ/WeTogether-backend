package com.mystery.dailyscheduleservice.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;

public record DailyScheduleRequest(
        @NotNull(message = "Start time cannot be null") LocalTime startTime,
        @NotNull(message = "End time cannot be null") LocalTime endTime,
        @NotNull(message = "Activity cannot be null") String activity,
        @NotNull(message = "Show kind cannot be null") byte showKind,
        @NotNull(message = "scheduleTableNum cannot be null") byte scheduleTableNum
) {}