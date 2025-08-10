package com.mystery.loginservice.service;

import com.mystery.loginservice.dto.LoginRequest;
import com.mystery.loginservice.dto.UserDTO;
import com.mystery.loginservice.exception.BizException;
import com.mystery.loginservice.log.LogPublisher;
import com.mystery.loginservice.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
public class LoginService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final LogPublisher logPublisher;

    public LoginService(UserRepository userRepository,
                        PasswordEncoder passwordEncoder,
                        LogPublisher logPublisher) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.logPublisher = logPublisher;
    }

    public Mono<UserDTO> authenticate(String traceId, LoginRequest request) {
        return Mono.just(request.identifier())
                .flatMap(identifier -> {
                    String loginType = detectLoginType(identifier);
                    return switch (loginType) {
                        case "phone" ->
                                authenticateByPhone(traceId, identifier, request.password());
                        case "email" ->
                                authenticateByEmail(traceId, identifier, request.password());
                        default ->
                                Mono.error(new BizException(400, "登录方式无效，仅支持 phone 或 email"));
                    };
                });
    }

    private String detectLoginType(String identifier) {
        if (identifier == null) {
            return "unknown";
        }
        if (identifier.matches("^1[3-9]\\d{9}$")) {
            return "phone";
        }
        if (identifier.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
            return "email";
        }
        return "unknown";
    }

    private Mono<UserDTO> authenticateByPhone(String traceId, String phone, String password) {
        return userRepository.findByPhone(phone)
                .flatMap(user -> {
                    if (passwordEncoder.matches(password, user.getPasswordHash())) {
                        logAsync(traceId, "登录成功 userId=" + user.getUserId());
                        return Mono.just(user.toUserDTO());
                    } else {
                        return Mono.error(new BizException(401, "密码错误"));
                    }
                })
                .switchIfEmpty(Mono.error(new BizException(404, "用户不存在")));
    }

    private Mono<UserDTO> authenticateByEmail(String traceId, String email, String password) {
        return userRepository.findByEmail(email)
                .flatMap(user -> {
                    if (passwordEncoder.matches(password, user.getPasswordHash())) {
                        logAsync(traceId, "登录成功 userId=" + user.getUserId());
                        return Mono.just(user.toUserDTO());
                    } else {
                        return Mono.error(new BizException(401, "密码错误"));
                    }
                })
                .switchIfEmpty(Mono.error(new BizException(404, "用户不存在")));
    }

    // 提取公共异步日志记录方法
    private void logAsync(String traceId, String message) {
        Mono.fromRunnable(() -> logPublisher.info(traceId, message))
                .subscribeOn(Schedulers.boundedElastic())
                .onErrorResume(ex -> {
                    logPublisher.error(traceId, "异步日志记录失败: " + ex.getMessage());
                    return Mono.empty();
                })
                .subscribe();
    }
}