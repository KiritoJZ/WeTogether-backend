package com.mystery.friendservice.dto;

import jakarta.validation.constraints.NotNull;

public record FriendRequestReplyDto(@NotNull Long requestId) {}