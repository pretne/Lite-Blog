package com.blog.dto;

import java.time.LocalDateTime;

/**
 * 通知对外传输对象。
 * 用于前端展示通知列表、私信记录和未读状态。
 */
public class NotificationDTO {
    private Long id;
    private Long userId;
    private Long actorId;
    private String actorNickName;
    private String actorAvatar;
    private String type;  // like, favorite, follow
    private Long articleId;
    private String articleTitle;
    private String messageContent;
    private LocalDateTime createdAt;
    private Boolean isRead;

    public NotificationDTO() {}

    public NotificationDTO(Long id, Long userId, Long actorId, String actorNickName, String actorAvatar,
                          String type, Long articleId, String articleTitle, String messageContent,
                          LocalDateTime createdAt, Boolean isRead) {
        this.id = id;
        this.userId = userId;
        this.actorId = actorId;
        this.actorNickName = actorNickName;
        this.actorAvatar = actorAvatar;
        this.type = type;
        this.articleId = articleId;
        this.articleTitle = articleTitle;
        this.messageContent = messageContent;
        this.createdAt = createdAt;
        this.isRead = isRead;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getActorId() {
        return actorId;
    }

    public void setActorId(Long actorId) {
        this.actorId = actorId;
    }

    public String getActorNickName() {
        return actorNickName;
    }

    public void setActorNickName(String actorNickName) {
        this.actorNickName = actorNickName;
    }

    public String getActorAvatar() {
        return actorAvatar;
    }

    public void setActorAvatar(String actorAvatar) {
        this.actorAvatar = actorAvatar;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getArticleId() {
        return articleId;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    public String getArticleTitle() {
        return articleTitle;
    }

    public void setArticleTitle(String articleTitle) {
        this.articleTitle = articleTitle;
    }

    public String getMessageContent() {
        return messageContent;
    }

    public void setMessageContent(String messageContent) {
        this.messageContent = messageContent;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Boolean getIsRead() {
        return isRead;
    }

    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
    }
}
