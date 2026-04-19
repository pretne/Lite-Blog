package com.blog.dto;

/**
 * 私信请求 DTO。
 * 包含接收方用户 ID 和消息内容。
 */
public class PrivateMessageRequest {
    private Long receiverId;
    private String content;

    public PrivateMessageRequest() {}

    public Long getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Long receiverId) {
        this.receiverId = receiverId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
