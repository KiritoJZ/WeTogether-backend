package com.mystery.registerservice.controller;

import com.mystery.registerservice.dto.RegisterRequest;
import com.mystery.registerservice.service.RegisterService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class RegisterController {

    private final RegisterService registerService;

    public RegisterController(RegisterService registerService) {
        this.registerService = registerService;
    }

    @PostMapping
    public Mono<ResponseEntity<Map<String, Object>>> register(@RequestHeader("X-Trace-Id") String traceId,
                                                              @Valid @RequestBody RegisterRequest request) {
        return registerService.registerUser(traceId, request.phone(), request.email(), request.password())
                .flatMap(user -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("code", 1000);
                    response.put("message", "注册成功");
                    return Mono.just(ResponseEntity.status(HttpStatus.CREATED).body(response));
                });
    }
}