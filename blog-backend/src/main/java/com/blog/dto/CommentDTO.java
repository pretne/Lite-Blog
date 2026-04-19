package com.blog.dto;

import java.time.LocalDateTime;

/**
 * 评论对外传输对象。
 * 包含作者信息、回复目标和点赞状态。
 */
public class CommentDTO {
    private Long id;
    private String content;
    private Long authorId;
    private String authorName;
    private String authorNickName;
    private Long articleId;
    private LocalDateTime createdAt;
    private Long parentId;
    private String replyToAuthorName;
    private String replyToAuthorNickName;
    private Long likeCount;
    private Boolean isLiked;

    public CommentDTO() {}

    public CommentDTO(Long id, String content, Long authorId, String authorName, String authorNickName, Long articleId,
            LocalDateTime createdAt, Long parentId, String replyToAuthorName, String replyToAuthorNickName,
            Long likeCount, Boolean isLiked) {
        this.id = id;
        this.content = content;
        this.authorId = authorId;
        this.authorName = authorName;
        this.authorNickName = authorNickName;
        this.articleId = articleId;
        this.createdAt = createdAt;
        this.parentId = parentId;
        this.replyToAuthorName = replyToAuthorName;
        this.replyToAuthorNickName = replyToAuthorNickName;
        this.likeCount = likeCount;
        this.isLiked = isLiked;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getAuthorNickName() {
        return authorNickName;
    }

    public void setAuthorNickName(String authorNickName) {
        this.authorNickName = authorNickName;
    }

    public Long getArticleId() {
        return articleId;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getReplyToAuthorName() {
        return replyToAuthorName;
    }

    public void setReplyToAuthorName(String replyToAuthorName) {
        this.replyToAuthorName = replyToAuthorName;
    }

    public String getReplyToAuthorNickName() {
        return replyToAuthorNickName;
    }

    public void setReplyToAuthorNickName(String replyToAuthorNickName) {
        this.replyToAuthorNickName = replyToAuthorNickName;
    }

    public Long getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Long likeCount) {
        this.likeCount = likeCount;
    }

    public Boolean getIsLiked() {
        return isLiked;
    }

    public void setIsLiked(Boolean isLiked) {
        this.isLiked = isLiked;
    }
}
