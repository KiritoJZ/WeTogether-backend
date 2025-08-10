package com.mystery.registerservice.repository;

import com.mystery.registerservice.model.User;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Mono;

public interface UserRepository extends R2dbcRepository<User, Long> {
    Mono<User> findByPhone(String phone);
    Mono<User> findByEmail(String email);
}