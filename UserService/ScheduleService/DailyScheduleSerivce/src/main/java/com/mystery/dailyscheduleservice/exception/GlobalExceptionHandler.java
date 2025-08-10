package com.mystery.dailyscheduleservice.exception;

import com.mystery.dailyscheduleservice.log.LogPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {

    private final LogPublisher logPublisher;

    public GlobalExceptionHandler(LogPublisher logPublisher) {
        this.logPublisher = logPublisher;
    }

    @ExceptionHandler(BizException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleBiz(BizException ex,
                                                               ServerWebExchange exchange) {
        String traceId = exchange.getRequest().getHeaders().getFirst("X-Trace-Id");
        logPublisher.error(traceId, ex.getMessage());
        return Mono.just(ResponseEntity
                .status(ex.getCode())
                .body(Map.of(
                        "code", ex.getCode(),
                        "message", ex.getMessage(),
                        "path", exchange.getRequest().getPath().toString(),
                        "timestamp", LocalDateTime.now()
                )));
    }

    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleAll(Exception ex,
                                                               ServerWebExchange exchange) {
        String traceId = exchange.getRequest().getHeaders().getFirst("X-Trace-Id");
        logPublisher.error(traceId,"异常: " + ex.getMessage());
        return Mono.just(ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "code", HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        "message", ex.getMessage(),
                        "path", exchange.getRequest().getPath().toString(),
                        "timestamp", LocalDateTime.now()
                )));
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleValidation(
            WebExchangeBindException ex, ServerWebExchange exchange) {
        String traceId = UUID.randomUUID().toString();
        logPublisher.error(traceId,"异常: " + ex.getMessage());
        Map<String, String> fieldErrors = ex.getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fe -> fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "格式错误"
                ));

        return Mono.just(ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "code", HttpStatus.BAD_REQUEST.value(),
                        "message", "参数校验失败",
                        "errors", fieldErrors,
                        "path", exchange.getRequest().getPath().toString(),
                        "timestamp", LocalDateTime.now()
                )));
    }
}