package com.mystery.loginservice.model;


import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("user_info")
@Getter
@Setter
public class UserInfo {

    @Id
    @Column("id")
    private Long id;

    // 用户ID
    @Column("user_id")
    private Long userId;

    // 昵称
    @Column("nickname")
    private String nickname;

    // 头像URL
    @Column("avatar_url")
    private String avatarUrl;

    // 个性签名
    @Column("signature")
    private String signature;

    // 无参构造函数
    public UserInfo() {
    }


    // 全参构造函数
    public UserInfo(Long id, Long userId, String nickname, String avatarUrl, String signature) {
        this.id = id;
        this.userId = userId;
        this.nickname = nickname;
        this.avatarUrl = avatarUrl;
        this.signature = signature;
    }

}