package com.mystery.dailyscheduleservice.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import com.mystery.dailyscheduleservice.util.JwtUtil;
import com.mystery.dailyscheduleservice.service.DeleteDailyScheduleService;

@RestController
@RequestMapping("/api/user/dailySchedule")
public class DeleteDailyScheduleController {

    private final DeleteDailyScheduleService service;
    private final JwtUtil jwtUtil;

    public DeleteDailyScheduleController(DeleteDailyScheduleService service,
                                         JwtUtil jwtUtil) {
        this.service = service;
        this.jwtUtil = jwtUtil;
    }

    @DeleteMapping("/{scheduleId}")
    public Mono<ResponseEntity<Void>> delete(
            @RequestHeader("Authorization") String token,
            @RequestHeader("X-Trace-Id") String traceId,
            @PathVariable long scheduleId) {

        long userId = Long.parseLong(jwtUtil.extractUserId(token));
        return service.deleteDailySchedule(traceId,userId, scheduleId)
                .thenReturn(ResponseEntity.noContent().build());
    }
}
