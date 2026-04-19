package com.blog.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.blog.entity.Article;

@Repository
/**
 * 文章仓储。
 * 提供文章分页、搜索、按标签和状态筛选的查询能力。
 */
public interface ArticleRepository extends JpaRepository<Article, Long> {
    Page<Article> findByAuthorIdOrderByCreatedAtDesc(Long authorId, Pageable pageable);
    Page<Article> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("SELECT a FROM Article a WHERE a.author.id = :authorId AND (a.status IS NULL OR a.status != 'TAKEN_DOWN') ORDER BY a.createdAt DESC")
    Page<Article> findPublicByAuthorIdOrderByCreatedAtDesc(@Param("authorId") Long authorId, Pageable pageable);

    @Query("SELECT a FROM Article a WHERE (a.status IS NULL OR a.status != 'TAKEN_DOWN') ORDER BY a.createdAt DESC")
    Page<Article> findPublicArticlesOrderByCreatedAtDesc(Pageable pageable);

    @Query("SELECT a FROM Article a JOIN a.tags t WHERE t.name = :tagName AND (a.status IS NULL OR a.status != 'TAKEN_DOWN') ORDER BY a.createdAt DESC")
    Page<Article> findPublicByTagNameOrderByCreatedAtDesc(@Param("tagName") String tagName, Pageable pageable);

    Page<Article> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);
    
    @Query("SELECT a FROM Article a WHERE " +
            "(LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(a.content) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(a.summary) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND (a.status IS NULL OR a.status != 'TAKEN_DOWN') " +
           "ORDER BY a.createdAt DESC")
    Page<Article> searchArticles(@Param("keyword") String keyword, Pageable pageable);
}
