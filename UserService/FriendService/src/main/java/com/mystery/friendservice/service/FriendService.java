package com.mystery.friendservice.service;

import com.mystery.friendservice.exception.BizException;
import com.mystery.friendservice.log.LogPublisher;
import com.mystery.friendservice.model.FriendRequest;
import com.mystery.friendservice.repository.FriendRequestRepository;
import com.mystery.friendservice.repository.UserFriendRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class FriendService {

    private final FriendRequestService requestService;
    private final UserFriendService friendService;
    private final LogPublisher logPublisher;
    private final FriendRequestRepository reqRepo;
    private final UserFriendRepository friendRepo;

    public Mono<FriendRequest> sendRequest(String traceId, Long fromUserId, Long toUserId) {
        if (fromUserId.equals(toUserId)) {
            return Mono.error(new BizException(400, "不能向自己发请求"));
        }

        return checkRequestExists(fromUserId, toUserId)
                .flatMap(exists -> exists
                        ? Mono.error(new BizException(409, "已发送过请求"))
                        : checkAreFriends(fromUserId, toUserId)
                        .flatMap(areFriends -> areFriends
                                ? Mono.error(new BizException(409, "已经是好友"))
                                : createRequest(traceId, fromUserId, toUserId)));
    }

    private Mono<Boolean> checkRequestExists(Long fromUserId, Long toUserId) {
        return reqRepo.existsByFromUserIdAndToUserIdAndStatus(fromUserId, toUserId, FriendRequest.Status.PENDING);
    }

    private Mono<Boolean> checkAreFriends(Long fromUserId, Long toUserId) {
        return friendRepo.existsByUserIdAndFriendId(fromUserId, toUserId);
    }

    private Mono<FriendRequest> createRequest(String traceId, Long fromUserId, Long toUserId) {
        return reqRepo.save(FriendRequest.builder()
                        .fromUserId(fromUserId)
                        .toUserId(toUserId)
                        .status(FriendRequest.Status.PENDING)
                        .createdAt(LocalDateTime.now())
                        .build())
                .doOnSuccess(v -> logPublisher.info(traceId, "好友请求发送成功，fromUserId=" + fromUserId + ", toUserId=" + toUserId)
                        .subscribeOn(Schedulers.boundedElastic()) // 确保在不同的线程中执行
                        .subscribe());
    }

    public Mono<Void> acceptRequest(String traceId, Long fromUserId, Long toUserId) {
        return requestService.findPendingRequest(fromUserId, toUserId)
                .flatMap(req -> {
                    req.setStatus(FriendRequest.Status.ACCEPTED);
                    return requestService.save(req)
                            .then(friendService.addBoth(req.getFromUserId(), req.getToUserId()))
                            .doOnSuccess(v -> logPublisher.info(traceId, "好友请求接受成功，fromUserId=" + fromUserId + ", toUserId=" + toUserId)
                                    .subscribeOn(Schedulers.boundedElastic())
                                    .subscribe());
                });
    }

    public Mono<Void> rejectRequest(String traceId, Long requestId, Long currentUserId) {
        return requestService.findPendingRequest(requestId, currentUserId)
                .flatMap(req -> {
                    req.setStatus(FriendRequest.Status.REJECTED);
                    return requestService.save(req)
                            .doOnSuccess(v -> logPublisher.info(traceId, "好友请求拒绝成功，requestId=" + requestId + ", currentUserId=" + currentUserId)
                                    .subscribeOn(Schedulers.boundedElastic())
                                    .subscribe())
                            .then();
                });
    }

    public Mono<Void> removeFriend(String traceId, Long userId, Long friendId) {
        return friendService.removeBoth(userId, friendId)
                .doOnSuccess(v -> logPublisher.info(traceId, "好友删除成功，userId=" + userId + ", friendId=" + friendId)
                        .subscribeOn(Schedulers.boundedElastic())
                        .subscribe());
    }
}