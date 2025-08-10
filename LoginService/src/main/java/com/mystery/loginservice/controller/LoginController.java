package com.mystery.loginservice.controller;

import com.mystery.loginservice.dto.LoginRequest;
import com.mystery.loginservice.service.LoginService;
import com.mystery.loginservice.util.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class LoginController {

    private final LoginService loginService;
    private final JwtUtil jwtUtil;

    public LoginController(LoginService loginService, JwtUtil jwtUtil) {
        this.loginService = loginService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping
    public Mono<ResponseEntity<Map<String, Object>>> login(@RequestHeader("X-Trace-Id") String traceId,
                                                           @RequestBody LoginRequest request) {
        return loginService.authenticate(traceId,request)
                .flatMap(userDTO -> {
                    String token = jwtUtil.generateToken(userDTO.id().toString());
                    return Mono.just(ResponseEntity.ok(Map.of(
                            "code", 1000,
                            "message", "success",
                            "user", userDTO,
                            "token", token
                    )));
                });
    }
}