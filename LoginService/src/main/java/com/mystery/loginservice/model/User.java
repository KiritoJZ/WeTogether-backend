package com.mystery.loginservice.model;

import com.mystery.loginservice.dto.UserDTO;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("users")
@Getter
@Setter
public class User {
    @Id
    @Column("id")
    private long userId;

    @Column("password_hash")
    private String passwordHash;

    @Column("email")
    private String email;

    @Column("status")
    private UserStatus status;

    @Column("phone")
    private String phone;

    public User() {}

    public UserDTO toUserDTO() {
        return new UserDTO(
                this.getUserId(),
                this.getEmail(),
                this.getStatus(),
                this.getPhone()
        );
    }

    public enum UserStatus {
        ACTIVE, SUSPENDED, DELETED
    }
}