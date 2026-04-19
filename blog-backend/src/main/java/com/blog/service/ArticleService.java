package com.blog.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.blog.constant.RedisKeyConstant;
import com.blog.dto.ArticleDTO;
import com.blog.entity.Article;
import com.blog.entity.Tag;
import com.blog.entity.User;
import com.blog.repository.ArticleFavoriteRepository;
import com.blog.repository.ArticleLikeRepository;
import com.blog.repository.ArticleRepository;
import com.blog.repository.TagRepository;
import com.blog.repository.UserRepository;
import com.blog.util.RedisUtil;

@Service
/**
 * 文章服务。
 * 负责文章的查询、创建、更新、删除、审核、标签解析和缓存管理。
 */
public class ArticleService {
    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ArticleLikeRepository articleLikeRepository;

    @Autowired
    private ArticleFavoriteRepository articleFavoriteRepository;

    @Autowired
    private ArticleImageService articleImageService;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private NotificationService notificationService;

    /**
     * 获取公开文章列表。
     */
    public Page<ArticleDTO> getAllArticles(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Article> articles = articleRepository.findPublicArticlesOrderByCreatedAtDesc(pageable);
        return articles.map(this::convertToDTO);
    }

    /**
     * 按标签查询公开文章。
     */
    public Page<ArticleDTO> getArticlesByTag(String tagName, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Article> articles = articleRepository.findPublicByTagNameOrderByCreatedAtDesc(tagName, pageable);
        return articles.map(this::convertToDTO);
    }

    /**
     * 按关键字搜索文章标题、正文和摘要。
     */
    public Page<ArticleDTO> searchArticles(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Article> articles = articleRepository.searchArticles(keyword, pageable);
        return articles.map(this::convertToDTO);
    }

    /**
     * 查询某个作者的文章列表。
     * 作者本人和管理员可以看到全部文章，其他人只能看到公开内容。
     */
    public Page<ArticleDTO> getUserArticles(Long userId, Long requesterId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        if (canSeeAllAuthorArticles(userId, requesterId)) {
            return articleRepository.findByAuthorIdOrderByCreatedAtDesc(userId, pageable).map(this::convertToDTO);
        }
        return articleRepository.findPublicByAuthorIdOrderByCreatedAtDesc(userId, pageable).map(this::convertToDTO);
    }

    public Page<ArticleDTO> getArticlesByAuthor(Long userId, Pageable pageable) {
        Page<Article> articles = articleRepository.findByAuthorIdOrderByCreatedAtDesc(userId, pageable);
        return articles.map(this::convertToDTO);
    }

    /**
     * 获取文章详情。
     * 先查缓存，再查数据库，并在公开文章场景下回写缓存。
     */
    public ArticleDTO getArticleById(Long id, Long requesterId) {
        // 先从缓存中获取
        String cacheKey = RedisKeyConstant.buildArticleDetailKey(id);
        ArticleDTO cached = redisUtil.get(cacheKey, ArticleDTO.class);
        if (cached != null && !"TAKEN_DOWN".equals(cached.getStatus())) {
            return cached;
        }

        // 缓存未命中，从数据库查询
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("文章不存在"));

        if ("TAKEN_DOWN".equals(article.getStatus())
                && !canSeeRestrictedArticle(article, requesterId)) {
            throw new RuntimeException("文章暂不可见");
        }
        article.setViewCount(article.getViewCount() + 1);
        articleRepository.save(article);
        
        ArticleDTO dto = convertToDTO(article);
        // 仅公开文章存入缓存，避免受限可见内容误缓存
        if (!"TAKEN_DOWN".equals(article.getStatus())) {
            redisUtil.set(cacheKey, dto, RedisKeyConstant.ARTICLE_DETAIL_EXPIRE);
        }
        return dto;
    }

        /**
         * 创建文章。
         * 创建完成后清理文章列表缓存，避免列表数据过期。
         */
        public ArticleDTO createArticle(Long userId, String title, String content, String summary,
            java.util.List<String> tags) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Article article = new Article();
        article.setTitle(title);
        article.setContent(content == null ? "" : content);
        article.setSummary(summary);
        article.setAuthor(user);
        article.setViewCount(0);
        article.setTags(resolveTags(tags));

        Article saved = articleRepository.save(article);
        
        // 清除文章列表缓存（使用通配符删除所有列表缓存）
        clearArticleListCache();
        
        return convertToDTO(saved);
    }

    /**
     * 创建文章并同时保存图片。
     */
    @Transactional
        public ArticleDTO createArticleWithImages(Long userId, String title, String content, String summary,
            java.util.List<MultipartFile> images, java.util.List<String> tags) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Article article = new Article();
        article.setTitle(title);
        article.setContent(content == null ? "" : content);
        article.setSummary(summary);
        article.setAuthor(user);
        article.setViewCount(0);
        article.setTags(resolveTags(tags));

        Article saved = articleRepository.save(article);
        articleImageService.saveImages(saved, images);
        return convertToDTO(saved);
    }

    /**
     * 更新文章。
     * 只允许作者本人修改，更新后会重置审核状态并清理缓存。
     */
    public ArticleDTO updateArticle(Long id, Long userId, String title, String content, String summary) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("文章不存在"));

        if (!article.getAuthor().getId().equals(userId)) {
            throw new RuntimeException("无权修改他人文章");
        }

        article.setTitle(title);
        article.setContent(content);
        article.setSummary(summary);
        article.setStatus("APPROVED");
        article.setModerationRemark(null);

        Article updated = articleRepository.save(article);
        
        // 清除文章详情缓存
        String cacheKey = RedisKeyConstant.buildArticleDetailKey(id);
        redisUtil.del(cacheKey);
        
        // 清除文章列表缓存
        clearArticleListCache();
        
        return convertToDTO(updated);
    }

    /**
     * 删除文章。
     * 只允许作者本人删除，并同步清理缓存。
     */
    public void deleteArticle(Long id, Long userId) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("文章不存在"));

        if (!article.getAuthor().getId().equals(userId)) {
            throw new RuntimeException("无权删除他人文章");
        }

        articleRepository.delete(article);
        
        // 清除文章详情缓存
        String cacheKey = RedisKeyConstant.buildArticleDetailKey(id);
        redisUtil.del(cacheKey);
        
        // 清除文章列表缓存
        clearArticleListCache();
    }

    /**
     * 将文章实体转换成 DTO。
     * 这里会补充点赞数、收藏数、图片地址和标签名称。
     */
    private ArticleDTO convertToDTO(Article article) {
        long likeCount = articleLikeRepository.countByArticleId(article.getId());
        long favoriteCount = articleFavoriteRepository.countByArticleId(article.getId());
        java.util.List<String> imageUrls = articleImageService.getImageUrls(article.getId());
        java.util.List<String> tags = article.getTags() == null
                ? java.util.Collections.emptyList()
                : article.getTags().stream().map(Tag::getName).toList();
        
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
                tags,
                article.getStatus(),
                article.getModerationRemark()
        );
    }

            /**
             * 获取后台文章列表。
             */
            public Page<ArticleDTO> getAdminArticles(int page, int size, Long adminUserId, String status) {
                assertAdmin(adminUserId);
                Pageable pageable = PageRequest.of(page, size);
                if (status == null || status.isBlank() || "ALL".equalsIgnoreCase(status)) {
                    return articleRepository.findAllByOrderByCreatedAtDesc(pageable).map(this::convertToDTO);
                }
                return articleRepository.findByStatusOrderByCreatedAtDesc(status.toUpperCase(), pageable).map(this::convertToDTO);
            }

            /**
             * 审核通过文章。
             */
            @Transactional
            public ArticleDTO approveArticle(Long articleId, Long adminUserId, String remark) {
            User admin = assertAdmin(adminUserId);
            Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));

            article.setStatus(null);
            article.setModerationRemark(remark == null || remark.isBlank() ? "恢复发布" : remark.trim());
            article.setModeratedAt(LocalDateTime.now());
            article.setModeratedBy(admin);

            Article saved = articleRepository.save(article);
            clearArticleListCache();
            redisUtil.del(RedisKeyConstant.buildArticleDetailKey(articleId));
            return convertToDTO(saved);
            }

            /**
             * 将文章下架。
             * 下架后会通知作者，并清理详情和列表缓存。
             */
            @Transactional
            public ArticleDTO takeDownArticle(Long articleId, Long adminUserId, String reason) {
            User admin = assertAdmin(adminUserId);
            Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));

            String normalizedReason = (reason == null || reason.isBlank()) ? "内容违规，已下架" : reason.trim();
            article.setStatus("TAKEN_DOWN");
            article.setModerationRemark(normalizedReason);
            article.setModeratedAt(LocalDateTime.now());
            article.setModeratedBy(admin);

            Article saved = articleRepository.save(article);
            clearArticleListCache();
            redisUtil.del(RedisKeyConstant.buildArticleDetailKey(articleId));

            notificationService.createWarningNotification(
                article.getAuthor().getId(),
                adminUserId,
                article.getId(),
                "您的文章《" + article.getTitle() + "》被标记为不合格，访问受限。原因：" + normalizedReason
            );

            return convertToDTO(saved);
            }

            /**
             * 向作者发送警告通知。
             */
            @Transactional
            public void warnAuthor(Long articleId, Long adminUserId, String message) {
            assertAdmin(adminUserId);
            Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));

            String warnMessage = (message == null || message.isBlank())
                ? "请注意社区规范，避免发布违规内容"
                : message.trim();

            notificationService.createWarningNotification(
                article.getAuthor().getId(),
                adminUserId,
                article.getId(),
                "管理员警告：" + warnMessage
            );
            }

            /**
             * 校验当前用户是否是管理员。
             */
            private User assertAdmin(Long userId) {
            User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
            if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
                throw new RuntimeException("无管理员权限");
            }
            return user;
            }

        /**
         * 判断当前请求者是否可以查看某个作者的全部文章。
         */
        private boolean canSeeAllAuthorArticles(Long authorId, Long requesterId) {
            if (requesterId == null) {
                return false;
            }
            if (authorId.equals(requesterId)) {
                return true;
            }
            return isAdmin(requesterId);
        }

        /**
         * 判断当前请求者是否可以查看被限制的文章。
         */
        private boolean canSeeRestrictedArticle(Article article, Long requesterId) {
            if (requesterId == null) {
                return false;
            }
            if (article.getAuthor() != null && article.getAuthor().getId().equals(requesterId)) {
                return true;
            }
            return isAdmin(requesterId);
        }

        /**
         * 判断用户是否是管理员。
         */
        private boolean isAdmin(Long userId) {
            return userRepository.findById(userId)
                    .map(u -> "ADMIN".equalsIgnoreCase(u.getRole()))
                    .orElse(false);
        }

    /**
     * 根据标签名称列表解析并创建/复用标签实体。
     */
    private java.util.List<Tag> resolveTags(java.util.List<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty()) {
            return java.util.Collections.emptyList();
        }

        java.util.List<Tag> tags = new java.util.ArrayList<>();
        boolean hasNewTag = false;
        
        for (String raw : tagNames) {
            if (raw == null) {
                continue;
            }
            String name = raw.trim();
            if (name.isEmpty()) {
                continue;
            }
            java.util.Optional<Tag> existingTag = tagRepository.findByNameIgnoreCase(name);
            if (existingTag.isPresent()) {
                tags.add(existingTag.get());
            } else {
                Tag newTag = tagRepository.save(new Tag(name));
                tags.add(newTag);
                hasNewTag = true;
            }
        }
        
        // 如果有新标签，清除标签列表缓存
        if (hasNewTag) {
            redisUtil.del(RedisKeyConstant.TAG_LIST);
        }
        
        return tags;
    }

    /**
     * 清除文章列表相关的所有缓存
     * 使用通配符模式删除所有article:list:*的键
     */
    /**
     * 清理文章列表相关缓存键。
     */
    private void clearArticleListCache() {
        // 注意：这是简化版本，实际生产环境建议使用Redis的SCAN命令遍历删除
        // 这里暂时清除一些常见的缓存键
        for (int page = 0; page < 10; page++) {
            for (int size : new int[]{10, 20}) {
                String key = RedisKeyConstant.buildArticleListKey(page, size, null);
                redisUtil.del(key);
            }
        }
    }
}
