package com.blog.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.blog.entity.ArticleImage;

/**
 * 文章图片仓储。
 * 提供按文章 ID 读取图片列表的能力。
 */
public interface ArticleImageRepository extends JpaRepository<ArticleImage, Long> {
    List<ArticleImage> findByArticleIdOrderByCreatedAtAsc(Long articleId);
}
