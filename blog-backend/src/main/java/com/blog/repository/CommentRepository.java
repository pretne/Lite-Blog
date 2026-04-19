package com.blog.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.blog.entity.Comment;

@Repository
/**
 * 评论仓储。
 * 提供按文章、作者和父评论查询评论的能力。
 */
public interface CommentRepository extends JpaRepository<Comment, Long> {
    Page<Comment> findByArticleId(Long articleId, Pageable pageable);
    Page<Comment> findByArticleIdOrderByCreatedAtAsc(Long articleId, Pageable pageable);
    Page<Comment> findByAuthorId(Long authorId, Pageable pageable);
    java.util.List<Comment> findByParentCommentId(Long parentId);
}
