package com.blog.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.blog.dto.ArticleDTO;
import com.blog.entity.Article;
import com.blog.entity.ArticleFavorite;
import com.blog.entity.User;
import com.blog.repository.ArticleFavoriteRepository;
import com.blog.repository.ArticleLikeRepository;
import com.blog.repository.ArticleRepository;
import com.blog.repository.UserRepository;

@Service
/**
 * 文章收藏服务。
 * 负责收藏、取消收藏、状态查询和收藏列表拼装。
 */
public class ArticleFavoriteService {
    @Autowired
    private ArticleFavoriteRepository articleFavoriteRepository;

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ArticleLikeRepository articleLikeRepository;
    
    @Autowired
    private ArticleImageService articleImageService;

    @Autowired
    private NotificationService notificationService;

    /**
     * 收藏文章。
     */
    @Transactional
    public void favoriteArticle(Long userId, Long articleId) {
        // 检查是否已收藏
        if (articleFavoriteRepository.existsByUserIdAndArticleId(userId, articleId)) {
            throw new RuntimeException("已经收藏过了");
        }

        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        ArticleFavorite favorite = new ArticleFavorite(user, article);
        articleFavoriteRepository.save(favorite);

        // 创建收藏通知
        notificationService.createNotification(article.getAuthor().getId(), userId, "favorite", articleId);
    }

    /**
     * 取消收藏文章。
     */
    @Transactional
    public void unfavoriteArticle(Long userId, Long articleId) {
        if (!articleFavoriteRepository.existsByUserIdAndArticleId(userId, articleId)) {
            throw new RuntimeException("还未收藏");
        }

        articleFavoriteRepository.deleteByUserIdAndArticleId(userId, articleId);
    }

    /**
     * 判断用户是否收藏了指定文章。
     */
    public boolean isFavorited(Long userId, Long articleId) {
        return articleFavoriteRepository.existsByUserIdAndArticleId(userId, articleId);
    }

    /**
     * 获取文章收藏数。
     */
    public long getFavoriteCount(Long articleId) {
        return articleFavoriteRepository.countByArticleId(articleId);
    }

    /**
     * 获取用户收藏过的文章列表。
     */
    public Page<ArticleDTO> getUserFavorites(Long userId, Pageable pageable) {
        return articleFavoriteRepository.findByUserId(userId, pageable)
                .map(favorite -> convertToDTO(favorite.getArticle()));
    }

    /**
     * 将文章实体转换成文章 DTO。
     */
    private ArticleDTO convertToDTO(Article article) {
        long likeCount = articleLikeRepository.countByArticleId(article.getId());
        long favoriteCount = articleFavoriteRepository.countByArticleId(article.getId());
        java.util.List<String> imageUrls = articleImageService.getImageUrls(article.getId());
        java.util.List<String> tags = article.getTags() == null
            ? java.util.Collections.emptyList()
            : article.getTags().stream().map(com.blog.entity.Tag::getName).toList();
        
        return new ArticleDTO(
                article.getId(),
                article.getTitle(),
                article.getContent(),
                article.getSummary(),
                article.getAuthor().getId(),
                article.getAuthor().getUsername(),
                article.getAuthor().getNickName(),
            article.getAuthor().getAvatar(),
                article.getCreatedAt(),
                article.getUpdatedAt(),
                article.getViewCount(),
                likeCount,
                favoriteCount,
            imageUrls,
            tags
        );
    }
}
