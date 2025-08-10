package com.mystery.friendservice.dto;

import jakarta.validation.constraints.NotNull;

public record FriendRequestAskDto(@NotNull Long targetUserId) {}