package com.blog.constant;

/**
 * Redis 键常量与构建工具。
 * 统一管理缓存前缀、键名构造方式和过期时间。
 */
public class RedisKeyConstant {

    /**
     * 文章列表缓存键前缀
     * 格式: article:list:page:{page}:size:{size}:tagId:{tagId}
     */
    public static final String ARTICLE_LIST_PREFIX = "article:list:";

    /**
     * 文章详情缓存键前缀
     * 格式: article:detail:{articleId}
     */
    public static final String ARTICLE_DETAIL_PREFIX = "article:detail:";

    /**
     * 用户信息缓存键前缀
     * 格式: user:info:{userId}
     */
    public static final String USER_INFO_PREFIX = "user:info:";

    /**
     * 标签列表缓存键
     * 格式: tag:list
     */
    public static final String TAG_LIST = "tag:list";

    /**
     * 文章点赞数缓存键前缀
     * 格式: article:like:count:{articleId}
     */
    public static final String ARTICLE_LIKE_COUNT_PREFIX = "article:like:count:";

    /**
     * 文章收藏数缓存键前缀
     * 格式: article:favorite:count:{articleId}
     */
    public static final String ARTICLE_FAVORITE_COUNT_PREFIX = "article:favorite:count:";

    /**
     * 用户未读消息数缓存键前缀
     * 格式: notification:unread:count:{userId}
     */
    public static final String NOTIFICATION_UNREAD_COUNT_PREFIX = "notification:unread:count:";

    /**
     * 热门文章列表缓存键
     * 格式: article:hot:list
     */
    public static final String ARTICLE_HOT_LIST = "article:hot:list";

    /**
     * 用户粉丝数缓存键前缀
     * 格式: user:follower:count:{userId}
     */
    public static final String USER_FOLLOWER_COUNT_PREFIX = "user:follower:count:";

    /**
     * 用户关注数缓存键前缀
     * 格式: user:following:count:{userId}
     */
    public static final String USER_FOLLOWING_COUNT_PREFIX = "user:following:count:";

    // 缓存过期时间(秒)
    public static final long ARTICLE_LIST_EXPIRE = 300; // 5分钟
    public static final long ARTICLE_DETAIL_EXPIRE = 600; // 10分钟
    public static final long USER_INFO_EXPIRE = 600; // 10分钟
    public static final long TAG_LIST_EXPIRE = 3600; // 1小时
    public static final long COUNT_EXPIRE = 300; // 5分钟
    public static final long HOT_LIST_EXPIRE = 1800; // 30分钟

    /**
     * 构建文章列表缓存键
     */
    public static String buildArticleListKey(int page, int size, Long tagId) {
        String key = ARTICLE_LIST_PREFIX + "page:" + page + ":size:" + size;
        if (tagId != null) {
            key += ":tagId:" + tagId;
        }
        return key;
    }

    /**
     * 构建文章详情缓存键
     */
    public static String buildArticleDetailKey(Long articleId) {
        return ARTICLE_DETAIL_PREFIX + articleId;
    }

    /**
     * 构建用户信息缓存键
     */
    public static String buildUserInfoKey(Long userId) {
        return USER_INFO_PREFIX + userId;
    }

    /**
     * 构建文章点赞数缓存键
     */
    public static String buildArticleLikeCountKey(Long articleId) {
        return ARTICLE_LIKE_COUNT_PREFIX + articleId;
    }

    /**
     * 构建文章收藏数缓存键
     */
    public static String buildArticleFavoriteCountKey(Long articleId) {
        return ARTICLE_FAVORITE_COUNT_PREFIX + articleId;
    }

    /**
     * 构建用户未读消息数缓存键
     */
    public static String buildNotificationUnreadCountKey(Long userId) {
        return NOTIFICATION_UNREAD_COUNT_PREFIX + userId;
    }

    /**
     * 构建用户粉丝数缓存键
     */
    public static String buildUserFollowerCountKey(Long userId) {
        return USER_FOLLOWER_COUNT_PREFIX + userId;
    }

    /**
     * 构建用户关注数缓存键
     */
    public static String buildUserFollowingCountKey(Long userId) {
        return USER_FOLLOWING_COUNT_PREFIX + userId;
    }
}
