package com.mystery.apigateway.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 网关统一异常处理
 * 优先级最高（@Order(-1)）
 */
@Component
@Order(-1) // 必须最高优先级，确保优先处理
public class GlobalGatewayExceptionHandler implements ErrorWebExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalGatewayExceptionHandler.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Mono<Void> handle(@NonNull ServerWebExchange exchange,@NonNull Throwable ex) {
        // 记录日志
        logger.error("网关异常捕获", ex);

        HttpStatusCode statusCode = HttpStatus.INTERNAL_SERVER_ERROR;
        String message = "服务器内部错误";

        // 根据异常类型返回不同状态码和消息
        switch (ex) {
            case ResponseStatusException rse -> {
                statusCode = rse.getStatusCode();
                message = rse.getReason() != null ? rse.getReason() : "未知状态";
            }
            case IllegalArgumentException iae -> {
                statusCode = HttpStatus.BAD_REQUEST;
                message = ex.getMessage() != null ? ex.getMessage() : "参数错误";
            }
            case io.jsonwebtoken.JwtException je -> {
                statusCode = HttpStatus.UNAUTHORIZED;
                message = "无效Token";
            }
            default -> {
            }
        }


        // 构建 JSON 错误响应
        Map<String, Object> body = Map.of(
                "code", statusCode.value(),
                "message", message
        );

        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(body);
        } catch (JsonProcessingException e) {
            bytes = ("{\"code\":500,\"message\":\"序列化错误\"}").getBytes(StandardCharsets.UTF_8);
        }

        // 设置响应头
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        exchange.getResponse().setStatusCode(statusCode);

        // 写入响应体
        DataBufferFactory bufferFactory = exchange.getResponse().bufferFactory();
        DataBuffer buffer = bufferFactory.wrap(bytes);
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }
}