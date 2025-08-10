package com.mystery.friendservice.model;
import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import lombok.Data;
import java.time.LocalDateTime;

@Builder
@Data
@Table("friend_request")
public class FriendRequest {
    @Id
    private Long id;
    @Column("from_user_id")
    private Long fromUserId;
    @Column("to_user_id")
    private Long toUserId;
    @Column("status")
    private Status status;
    @Column("created_at")
    private LocalDateTime createdAt;
    @Column("updated_at")
    private LocalDateTime updatedAt;

    public enum Status { PENDING, ACCEPTED, REJECTED }
}