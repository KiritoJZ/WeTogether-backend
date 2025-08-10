package com.mystery.apigateway.service;

import com.mystery.apigateway.dto.AccessLog;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class AccessLogProducer {

    private final RabbitTemplate rabbitTemplate;

    public AccessLogProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void send(AccessLog log) {
        rabbitTemplate.convertAndSend("log.access", "", log); // routingKey 为空
    }
}