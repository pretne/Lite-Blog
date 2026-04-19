package com.blog.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章对外传输对象。
 * 在实体基础上补充作者信息、统计信息、图片地址和标签名称。
 */
public class ArticleDTO {
    private Long id;
    private String title;
    private String content;
    private String summary;
    private Long authorId;
    private String authorName;
    private String authorNickName;
    private String authorAvatar;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer viewCount;
    private Long likeCount;
    private Long favoriteCount;
    private List<String> imageUrls;
    private List<String> tags;
    private String status;
    private String moderationRemark;

    public ArticleDTO() {}

    public ArticleDTO(Long id, String title, String content, String summary, Long authorId,
                     String authorName, String authorNickName, String authorAvatar, LocalDateTime createdAt,
                     LocalDateTime updatedAt, Integer viewCount, Long likeCount, Long favoriteCount,
                     List<String> imageUrls, List<String> tags) {
        this(id, title, content, summary, authorId, authorName, authorNickName, authorAvatar,
                createdAt, updatedAt, viewCount, likeCount, favoriteCount, imageUrls, tags, null, null);
    }

    public ArticleDTO(Long id, String title, String content, String summary, Long authorId, 
                     String authorName, String authorNickName, String authorAvatar, LocalDateTime createdAt, 
                     LocalDateTime updatedAt, Integer viewCount, Long likeCount, Long favoriteCount,
                     List<String> imageUrls, List<String> tags, String status, String moderationRemark) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.summary = summary;
        this.authorId = authorId;
        this.authorName = authorName;
        this.authorNickName = authorNickName;
        this.authorAvatar = authorAvatar;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.viewCount = viewCount;
        this.likeCount = likeCount;
        this.favoriteCount = favoriteCount;
        this.imageUrls = imageUrls;
        this.tags = tags;
        this.status = status;
        this.moderationRemark = moderationRemark;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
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

    public String getAuthorAvatar() {
        return authorAvatar;
    }

    public void setAuthorAvatar(String authorAvatar) {
        this.authorAvatar = authorAvatar;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Integer getViewCount() {
        return viewCount;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }

    public Long getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Long likeCount) {
        this.likeCount = likeCount;
    }

    public Long getFavoriteCount() {
        return favoriteCount;
    }

    public void setFavoriteCount(Long favoriteCount) {
        this.favoriteCount = favoriteCount;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getModerationRemark() {
        return moderationRemark;
    }

    public void setModerationRemark(String moderationRemark) {
        this.moderationRemark = moderationRemark;
    }
}
