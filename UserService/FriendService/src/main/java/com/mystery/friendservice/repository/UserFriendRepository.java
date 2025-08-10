package com.mystery.friendservice.repository;

import com.mystery.friendservice.model.UserFriend;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Mono;

public interface UserFriendRepository extends R2dbcRepository<UserFriend, Long> {
    Mono<Boolean> existsByUserIdAndFriendId(Long userId, Long friendId);

    Mono<Void> deleteByUserIdAndFriendId(Long userId, Long friendId);
}