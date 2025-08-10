package com.mystery.registerservice.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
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

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Column("email")
    private String email;

    @Column("status")
    private String status;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Column("phone")
    private String phone;

    public User() {}

    public User(String passwordHash, String email, String phone) {
        this.passwordHash = passwordHash;
        this.email = email;
        this.phone = phone;
        this.status = "ACTIVE";
    }
}