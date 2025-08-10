package com.mystery.friendservice.model;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("user_friends")
public class UserFriend {
    @Column("user_id")
    private Long userId;
    @Column("friend_id")
    private Long friendId;
    @Column("created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}