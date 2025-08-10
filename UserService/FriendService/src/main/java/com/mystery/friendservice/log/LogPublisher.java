package com.mystery.friendservice.log;

import com.mystery.friendservice.dto.LogEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Component
public class LogPublisher {

    private final RabbitTemplate rabbitTemplate;

    public LogPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public Mono<Void> info(String traceId, String msg) {
        return Mono.fromRunnable(() -> send("INFO", traceId, msg));
    }

    public Mono<Void> error(String traceId, String msg) {
        return Mono.fromRunnable(() -> send("ERROR", traceId, msg));
    }

    private void send(String level, String traceId, String msg) {
        rabbitTemplate.convertAndSend("log.business",
                "",
                new LogEvent(level, "LoginService", traceId, msg, Instant.now()));
    }
}