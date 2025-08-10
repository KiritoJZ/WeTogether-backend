package com.mystery.registerservice.service;

import com.mystery.registerservice.exception.BizException;
import com.mystery.registerservice.log.LogPublisher;
import com.mystery.registerservice.model.User;
import com.mystery.registerservice.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDateTime;

@Service
public class RegisterService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final LogPublisher logPublisher;

    public RegisterService(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           LogPublisher logPublisher) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.logPublisher = logPublisher;
    }

    public Mono<Long> registerUser(String traceId, String phone, String email, String password) {
        return userRepository.findByPhone(phone)
                .switchIfEmpty(userRepository.findByEmail(email))
                .flatMap(user -> Mono.error(new BizException(409, "手机或邮箱已被注册")))
                .then(Mono.defer(() -> {
                    User user = new User(passwordEncoder.encode(password), email, phone);
                    user.setStatus("ACTIVE");
                    user.setCreatedAt(LocalDateTime.now());
                    return userRepository.save(user)
                            .doOnSuccess(u -> {
                                // 异步记录日志
                                Mono.fromRunnable(() -> logPublisher.info(traceId, "注册成功 userId=" + u.getUserId()))
                                        .subscribeOn(Schedulers.boundedElastic())
                                        .subscribe();
                            })
                            .map(User::getUserId);
                }));
    }
}