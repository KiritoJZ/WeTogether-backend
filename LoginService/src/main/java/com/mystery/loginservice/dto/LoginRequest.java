package com.mystery.loginservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record LoginRequest(
        @NotBlank(message = "手机号或邮箱不能为空")
        @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$|^1[3-9]\\d{9}$", message = "手机号或邮箱格式不正确")
        String identifier, // 手机号或邮箱
        @NotBlank(message = "密码不能为空")
        String password,
        String traceId
) {}