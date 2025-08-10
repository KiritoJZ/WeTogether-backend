package com.mystery.friendservice.service;

import com.mystery.friendservice.exception.BizException;
import com.mystery.friendservice.model.UserFriend;
import com.mystery.friendservice.repository.UserFriendRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserFriendService {

    private final UserFriendRepository repo;

    public Mono<Void> addBoth(Long userA, Long userB) {
        if (userA.equals(userB))
            return Mono.error(new BizException(400, "不能和自己成为好友"));
        LocalDateTime now = LocalDateTime.now();
        return repo.save(new UserFriend(userA, userB, now))
                .then(repo.save(new UserFriend(userB, userA, now)))
                .then();
    }

    public Mono<Void> removeBoth(Long userA, Long userB) {
        if (userA.equals(userB))
            return Mono.error(new BizException(400, "不能删除自己"));
        return repo.deleteByUserIdAndFriendId(userA, userB)
                .then(repo.deleteByUserIdAndFriendId(userB, userA))
                .then();
    }
}