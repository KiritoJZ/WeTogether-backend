package com.mystery.friendservice.controller;

import com.mystery.friendservice.dto.FriendRequestAskDto;
import com.mystery.friendservice.dto.FriendRequestReplyDto;
import com.mystery.friendservice.service.FriendService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/friend")
@RequiredArgsConstructor
public class FriendController {

    private final FriendService orchestrator;

    /* 发送好友请求 */
    @PostMapping("/{userId}/request")
    public Mono<ResponseEntity<Map<String, Object>>> send(
            @PathVariable Long userId,
            @RequestHeader("X-Trace-Id") String traceId,
            @Valid @RequestBody FriendRequestAskDto dto) {
        return orchestrator.sendRequest(traceId,userId, dto.targetUserId())
                .thenReturn(ResponseEntity.status(HttpStatus.CREATED)
                        .body(Map.of("message", "好友请求已发送")));
    }

    /* 接受请求 */
    @PutMapping("/{userId}/accept")
    public Mono<ResponseEntity<Map<String, Object>>> accept(
            @PathVariable Long userId,
            @RequestHeader("X-Trace-Id") String traceId,
            @Valid @RequestBody FriendRequestReplyDto dto) {
        return orchestrator.acceptRequest(traceId,dto.requestId(), userId)
                .thenReturn(ResponseEntity.ok(Map.of("message", "已接受好友请求")));
    }

    /* 拒绝请求 */
    @PutMapping("/{userId}/reject")
    public Mono<ResponseEntity<Map<String, Object>>> reject(
            @PathVariable Long userId,
            @RequestHeader("X-Trace-Id") String traceId,
            @Valid @RequestBody FriendRequestReplyDto dto) {
        return orchestrator.rejectRequest(traceId,dto.requestId(), userId)
                .thenReturn(ResponseEntity.ok(Map.of("message", "已拒绝好友请求")));
    }

    /* 删除好友 */
    @DeleteMapping("/{userId}")
    public Mono<ResponseEntity<Void>> delete(
            @PathVariable Long userId,
            @RequestHeader("X-Trace-Id") String traceId,
            @Valid @RequestBody FriendRequestAskDto dto) {
        return orchestrator.removeFriend(traceId,userId, dto.targetUserId())
                .thenReturn(ResponseEntity.noContent().build());
    }
}