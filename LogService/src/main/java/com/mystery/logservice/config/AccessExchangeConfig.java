package com.mystery.logservice.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AccessExchangeConfig {

    public static final String ACCESS_EXCHANGE = "log.access";

    @Bean
    public FanoutExchange accessExchange() {
        return ExchangeBuilder.fanoutExchange(ACCESS_EXCHANGE).durable(true).build();
    }

    @Bean
    public Queue accessQueue() {
        return QueueBuilder.durable("log.access.queue").build();
    }

    @Bean
    public Binding accessBinding() {
        return BindingBuilder.bind(accessQueue()).to(accessExchange());
    }
}