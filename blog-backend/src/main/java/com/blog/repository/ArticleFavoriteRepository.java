package com.blog.repository;

import com.blog.entity.ArticleFavorite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
/**
 * 文章收藏仓储。
 * 提供收藏关系的增删查和分页查询。
 */
public interface ArticleFavoriteRepository extends JpaRepository<ArticleFavorite, Long> {
    Optional<ArticleFavorite> findByUserIdAndArticleId(Long userId, Long articleId);
    boolean existsByUserIdAndArticleId(Long userId, Long articleId);
    long countByArticleId(Long articleId);
    void deleteByUserIdAndArticleId(Long userId, Long articleId);
    Page<ArticleFavorite> findByUserId(Long userId, Pageable pageable);
}
