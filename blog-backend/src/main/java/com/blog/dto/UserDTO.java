package com.blog.dto;

import java.time.LocalDateTime;

/**
 * 用户对外传输对象。
 * 用于关注列表、粉丝列表和公开用户信息展示。
 */
public class UserDTO {
    private Long userId;
    private String username;
    private String nickName;
    private String email;
    private String avatar;
    private LocalDateTime createdAt;

    public UserDTO() {}

    public UserDTO(Long userId, String username, String nickName, String email, String avatar, LocalDateTime createdAt) {
        this.userId = userId;
        this.username = username;
        this.nickName = nickName;
        this.email = email;
        this.avatar = avatar;
        this.createdAt = createdAt;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
