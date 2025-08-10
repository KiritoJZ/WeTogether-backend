package com.mystery.dailyscheduleservice.controller;

import com.mystery.dailyscheduleservice.dto.DailyScheduleRequest;
import com.mystery.dailyscheduleservice.service.CreateDailyScheduleService;
import com.mystery.dailyscheduleservice.util.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/user/dailySchedule")
public class CreateDailyScheduleController {

    private final CreateDailyScheduleService service;
    private final JwtUtil jwtUtil;

    public CreateDailyScheduleController(CreateDailyScheduleService service,
                                         JwtUtil jwtUtil) {
        this.service = service;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping
    public Mono<ResponseEntity<Map<String, Object>>> create(
            @RequestHeader("Authorization") String token,
            @RequestHeader("X-Trace-Id") String traceId,
            @Valid @RequestBody Mono<DailyScheduleRequest> request) {

        String userIdStr = jwtUtil.extractUserId(token);
        if (userIdStr == null) {
            // 由全局异常处理器捕获 JwtException
            throw new io.jsonwebtoken.JwtException("Token 无效");
        }

        long userId = Long.parseLong(userIdStr);

        return request.flatMap(req ->
                service.createDailySchedule(
                        traceId,
                        userId,
                        req.startTime(),
                        req.endTime(),
                        req.activity(),
                        req.showKind(),
                        req.scheduleTableNum()
                ).map(ds -> ResponseEntity.ok(Map.of("message", "Created")))
        );
    }
}