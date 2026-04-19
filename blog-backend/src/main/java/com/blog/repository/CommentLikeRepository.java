package com.blog.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.blog.entity.CommentLike;

/**
 * 评论点赞仓储。
 * 提供评论点赞关系的查询、统计和删除操作。
 */
public interface CommentLikeRepository extends JpaRepository<CommentLike, Long> {
    boolean existsByUserIdAndCommentId(Long userId, Long commentId);
    long countByCommentId(Long commentId);
    void deleteByUserIdAndCommentId(Long userId, Long commentId);
    void deleteByCommentId(Long commentId);
}
