package com.mystery.friendservice.service;

import com.mystery.friendservice.exception.BizException;
import com.mystery.friendservice.model.FriendRequest;
import com.mystery.friendservice.repository.FriendRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class FriendRequestService {

    private final FriendRequestRepository reqRepo;

    public Mono<FriendRequest> findPendingRequest(Long requestId, Long toUserId) {
        return reqRepo.findByIdAndToUserId(requestId, toUserId)
                .switchIfEmpty(Mono.error(new BizException(404, "好友请求不存在")))
                .filter(r -> r.getStatus() == FriendRequest.Status.PENDING)
                .switchIfEmpty(Mono.error(new BizException(409, "好友请求状态异常")));
    }

    public Mono<FriendRequest> save(FriendRequest request) {
        request.setUpdatedAt(LocalDateTime.now());
        return reqRepo.save(request);
    }
}