package com.blog.dto;

import java.time.LocalDateTime;

/**
 * 私信会话摘要 DTO。
 * 用于展示对话对象、最后消息和未读数量。
 */
public class ConversationDTO {
    private Long otherUserId;
    private String otherUserNickName;
    private String otherUserAvatar;
    private String lastMessage;
    private LocalDateTime lastMessageTime;
    private Long unreadCount;

    public ConversationDTO() {}

    public ConversationDTO(Long otherUserId, String otherUserNickName, String otherUserAvatar,
                          String lastMessage, LocalDateTime lastMessageTime, Long unreadCount) {
        this.otherUserId = otherUserId;
        this.otherUserNickName = otherUserNickName;
        this.otherUserAvatar = otherUserAvatar;
        this.lastMessage = lastMessage;
        this.lastMessageTime = lastMessageTime;
        this.unreadCount = unreadCount;
    }

    // Getters and Setters
    public Long getOtherUserId() {
        return otherUserId;
    }

    public void setOtherUserId(Long otherUserId) {
        this.otherUserId = otherUserId;
    }

    public String getOtherUserNickName() {
        return otherUserNickName;
    }

    public void setOtherUserNickName(String otherUserNickName) {
        this.otherUserNickName = otherUserNickName;
    }

    public String getOtherUserAvatar() {
        return otherUserAvatar;
    }

    public void setOtherUserAvatar(String otherUserAvatar) {
        this.otherUserAvatar = otherUserAvatar;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public LocalDateTime getLastMessageTime() {
        return lastMessageTime;
    }

    public void setLastMessageTime(LocalDateTime lastMessageTime) {
        this.lastMessageTime = lastMessageTime;
    }

    public Long getUnreadCount() {
        return unreadCount;
    }

    public void setUnreadCount(Long unreadCount) {
        this.unreadCount = unreadCount;
    }
}
