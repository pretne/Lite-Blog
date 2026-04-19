package com.blog.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.blog.constant.RedisKeyConstant;
import com.blog.dto.ArticleDTO;
import com.blog.entity.Article;
import com.blog.entity.ArticleLike;
import com.blog.entity.User;
import com.blog.repository.ArticleFavoriteRepository;
import com.blog.repository.ArticleLikeRepository;
import com.blog.repository.ArticleRepository;
import com.blog.repository.UserRepository;
import com.blog.util.RedisUtil;

@Service
/**
 * 文章点赞服务。
 * 负责点赞、取消点赞、状态查询以及点赞列表拼装。
 */
public class ArticleLikeService {
    @Autowired
    private ArticleLikeRepository articleLikeRepository;

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ArticleFavoriteRepository articleFavoriteRepository;
    
    @Autowired
    private ArticleImageService articleImageService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private RedisUtil redisUtil;

    /**
     * 给文章点赞。
     * 会去重，并同步更新 Redis 计数和通知。
     */
    @Transactional
    public void likeArticle(Long userId, Long articleId) {
        // 检查是否已点赞
        if (articleLikeRepository.existsByUserIdAndArticleId(userId, articleId)) {
            throw new RuntimeException("已经点赞过了");
        }

        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        ArticleLike like = new ArticleLike(user, article);
        articleLikeRepository.save(like);

        // 更新Redis中的点赞数缓存
        String countKey = RedisKeyConstant.buildArticleLikeCountKey(articleId);
        if (redisUtil.hasKey(countKey)) {
            redisUtil.incr(countKey, 1);
        }

        // 清除文章详情缓存
        String detailKey = RedisKeyConstant.buildArticleDetailKey(articleId);
        redisUtil.del(detailKey);

        // 创建点赞通知
        notificationService.createNotification(article.getAuthor().getId(), userId, "like", articleId);
    }

    /**
     * 取消文章点赞。
     */
    @Transactional
    public void unlikeArticle(Long userId, Long articleId) {
        if (!articleLikeRepository.existsByUserIdAndArticleId(userId, articleId)) {
            throw new RuntimeException("还未点赞");
        }

        articleLikeRepository.deleteByUserIdAndArticleId(userId, articleId);

        // 更新Redis中的点赞数缓存
        String countKey = RedisKeyConstant.buildArticleLikeCountKey(articleId);
        if (redisUtil.hasKey(countKey)) {
            redisUtil.decr(countKey, 1);
        }

        // 清除文章详情缓存
        String detailKey = RedisKeyConstant.buildArticleDetailKey(articleId);
        redisUtil.del(detailKey);
    }

    /**
     * 判断某个用户是否点赞了指定文章。
     */
    public boolean isLiked(Long userId, Long articleId) {
        return articleLikeRepository.existsByUserIdAndArticleId(userId, articleId);
    }

    /**
     * 获取文章点赞数。
     */
    public long getLikeCount(Long articleId) {
        return articleLikeRepository.countByArticleId(articleId);
    }

    /**
     * 获取用户点赞过的文章列表。
     */
    public Page<ArticleDTO> getUserLikedArticles(Long userId, Pageable pageable) {
        Page<ArticleLike> likes = articleLikeRepository.findByUserId(userId, pageable);
        return likes.map(like -> {
            Article article = like.getArticle();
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
        });
    }
}
