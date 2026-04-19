package com.blog.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.blog.entity.ArticleLike;

@Repository
/**
 * 文章点赞仓储。
 * 提供点赞关系的增删查和分页查询。
 */
public interface ArticleLikeRepository extends JpaRepository<ArticleLike, Long> {
    Optional<ArticleLike> findByUserIdAndArticleId(Long userId, Long articleId);
    boolean existsByUserIdAndArticleId(Long userId, Long articleId);
    long countByArticleId(Long articleId);
    void deleteByUserIdAndArticleId(Long userId, Long articleId);
    Page<ArticleLike> findByUserId(Long userId, Pageable pageable);
}
