package com.mystery.loginservice.dto;

import com.mystery.loginservice.model.User;
import java.time.LocalDateTime;

public record UserDTO(
        Long id,
        String email,
        User.UserStatus status,
        String phone
) {}