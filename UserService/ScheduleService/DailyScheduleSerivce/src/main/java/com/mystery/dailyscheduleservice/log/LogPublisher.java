package com.mystery.dailyscheduleservice.log;

import com.mystery.dailyscheduleservice.dto.LogEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class LogPublisher {

    private final RabbitTemplate rabbitTemplate;

    public LogPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void info(String traceId, String msg) {
        send("INFO", traceId, msg);
    }
    public void error(String traceId, String msg) {
        send("ERROR", traceId, msg);
    }

    private void send(String level, String traceId, String msg) {
        rabbitTemplate.convertAndSend("log.business",
                "",
                new LogEvent(level, "LoginService", traceId, msg, Instant.now()));
    }
}