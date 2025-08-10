package com.mystery.friendservice.repository;

import com.mystery.friendservice.model.FriendRequest;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Mono;

public interface FriendRequestRepository extends R2dbcRepository<FriendRequest, Long> {
    Mono<Boolean> existsByFromUserIdAndToUserIdAndStatus(
            Long from, Long to, FriendRequest.Status status);
    Mono<FriendRequest> findByIdAndToUserId(Long id, Long toUserId);
}
