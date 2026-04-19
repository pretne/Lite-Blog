package com.blog.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.blog.constant.RedisKeyConstant;
import com.blog.dto.ConversationDTO;
import com.blog.dto.NotificationDTO;
import com.blog.entity.Article;
import com.blog.entity.Notification;
import com.blog.entity.User;
import com.blog.repository.ArticleRepository;
import com.blog.repository.NotificationRepository;
import com.blog.repository.UserRepository;
import com.blog.util.RedisUtil;

@Service
/**
 * 通知服务。
 * 统一负责站内通知、私信、未读数缓存和会话聚合。
 */
public class NotificationService {
    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private RedisUtil redisUtil;

    /**
     * 创建普通通知，例如点赞、收藏、关注和管理警告。
     */
    @Transactional
    public void createNotification(Long userId, Long actorId, String type, Long articleId) {
        // 不向自己发送通知
        if (userId.equals(actorId)) {
            return;
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        User actor = userRepository.findById(actorId)
                .orElseThrow(() -> new RuntimeException("执行操作的用户不存在"));

        Notification notification = new Notification(user, actor, type, articleId);
        notificationRepository.save(notification);

        // 更新Redis中的未读消息数
        String countKey = RedisKeyConstant.buildNotificationUnreadCountKey(userId);
        if (redisUtil.hasKey(countKey)) {
            redisUtil.incr(countKey, 1);
        }
    }

    /**
     * 创建私信消息。
     */
    @Transactional
    public void createPrivateMessage(Long receiverId, Long senderId, String content) {
        if (receiverId == null || senderId == null) {
            throw new RuntimeException("发送失败：用户信息无效");
        }

        String message = content == null ? "" : content.trim();
        if (message.isEmpty()) {
            throw new RuntimeException("私信内容不能为空");
        }
        if (message.length() > 1000) {
            throw new RuntimeException("私信内容不能超过1000个字符");
        }

        // 不向自己发送私信
        if (receiverId.equals(senderId)) {
            throw new RuntimeException("不能给自己发送私信");
        }

        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new RuntimeException("接收方用户不存在"));

        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("发送方用户不存在"));

        Notification notification = new Notification(receiver, sender, "private_message", null, message);
        notificationRepository.save(notification);

        String countKey = RedisKeyConstant.buildNotificationUnreadCountKey(receiverId);
        if (redisUtil.hasKey(countKey)) {
            redisUtil.incr(countKey, 1);
        }
    }

    /**
     * 创建警告通知。
     */
    @Transactional
    public void createWarningNotification(Long receiverId, Long adminId, Long articleId, String message) {
        if (receiverId == null || adminId == null) {
            throw new RuntimeException("警告发送失败：用户信息无效");
        }

        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new RuntimeException("接收方用户不存在"));
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("管理员用户不存在"));

        String content = (message == null || message.isBlank()) ? "请注意社区规范" : message.trim();
        Notification notification = new Notification(receiver, admin, "warning", articleId, content);
        notificationRepository.save(notification);

        String countKey = RedisKeyConstant.buildNotificationUnreadCountKey(receiverId);
        if (redisUtil.hasKey(countKey)) {
            redisUtil.incr(countKey, 1);
        }
    }

    /**
     * 分页获取用户通知。
     */
    public Page<NotificationDTO> getUserNotifications(Long userId, Pageable pageable) {
        Page<Notification> notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return notifications.map(this::convertToDTO);
    }

    /**
     * 获取用户未读通知列表。
     */
    public List<NotificationDTO> getUnreadNotifications(Long userId) {
        List<Notification> notifications = notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
        return notifications.stream().map(this::convertToDTO).toList();
    }

    /**
     * 获取用户未读通知数量，优先读取缓存。
     */
    public long getUnreadCount(Long userId) {
        // 先从缓存中获取
        String countKey = RedisKeyConstant.buildNotificationUnreadCountKey(userId);
        Object cached = redisUtil.get(countKey);
        if (cached != null) {
            return Long.parseLong(cached.toString());
        }

        // 缓存未命中，从数据库查询
        long count = notificationRepository.countByUserIdAndIsReadFalse(userId);
        
        // 存入缓存
        redisUtil.set(countKey, count, RedisKeyConstant.COUNT_EXPIRE);
        return count;
    }

    /**
     * 将单条通知标记为已读。
     */
    @Transactional
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("通知不存在"));
        
        if (!notification.getIsRead()) {
            notification.setIsRead(true);
            notificationRepository.save(notification);

            // 更新Redis中的未读消息数
            String countKey = RedisKeyConstant.buildNotificationUnreadCountKey(notification.getUser().getId());
            if (redisUtil.hasKey(countKey)) {
                redisUtil.decr(countKey, 1);
            }
        }
    }

    /**
     * 将用户的全部未读通知标记为已读。
     */
    @Transactional
    public void markAllAsRead(Long userId) {
        List<Notification> unreadNotifications = notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
        unreadNotifications.forEach(n -> n.setIsRead(true));
        notificationRepository.saveAll(unreadNotifications);

        // 清除Redis中的未读消息数缓存
        String countKey = RedisKeyConstant.buildNotificationUnreadCountKey(userId);
        redisUtil.del(countKey);
    }

    /**
     * 将通知实体转换为 DTO。
     */
    private NotificationDTO convertToDTO(Notification notification) {
        String articleTitle = "";
        if (notification.getArticleId() != null) {
            Article article = articleRepository.findById(notification.getArticleId()).orElse(null);
            if (article != null) {
                articleTitle = article.getTitle();
            }
        }

        return new NotificationDTO(
                notification.getId(),
                notification.getUser().getId(),
                notification.getActor().getId(),
                notification.getActor().getNickName(),
                notification.getActor().getAvatar(),
                notification.getType(),
                notification.getArticleId(),
                articleTitle,
                notification.getMessageContent(),
                notification.getCreatedAt(),
                notification.getIsRead()
        );
    }

    // 获取私信会话列表
    /**
     * 获取私信会话列表。
     */
    public List<ConversationDTO> getConversations(Long userId) {
        List<Notification> privateMessages = notificationRepository.findPrivateMessagesByUserId(userId);
        
        // 按发送者分组
        Map<Long, ConversationDTO> conversationMap = new HashMap<>();
        
        for (Notification message : privateMessages) {
                // 当前消息中，otherUser 是对方（收/发两种方向都要兼容）
                Long otherUserId = message.getActor().getId().equals(userId)
                    ? message.getUser().getId()
                    : message.getActor().getId();
            
            if (!conversationMap.containsKey(otherUserId)) {
                // 计算与该用户的未读消息数（仅统计当前用户接收到且未读的消息）
                long unreadCount = privateMessages.stream()
                    .filter(m -> m.getUser().getId().equals(userId)
                        && m.getActor().getId().equals(otherUserId)
                        && !m.getIsRead())
                        .count();

                User otherUser = message.getActor().getId().equals(userId)
                    ? message.getUser()
                    : message.getActor();
                
                conversationMap.put(otherUserId, new ConversationDTO(
                        otherUserId,
                    otherUser.getNickName(),
                    otherUser.getAvatar(),
                        message.getMessageContent(),
                        message.getCreatedAt(),
                        unreadCount
                ));
            }
        }
        
        // 转换为列表并按最后消息时间排序
        List<ConversationDTO> conversations = new ArrayList<>(conversationMap.values());
        conversations.sort((a, b) -> b.getLastMessageTime().compareTo(a.getLastMessageTime()));
        
        return conversations;
    }

    // 获取与某个用户的聊天记录
    /**
     * 获取两名用户之间的私信记录。
     */
    public List<NotificationDTO> getMessagesWithUser(Long userId, Long otherUserId) {
        List<Notification> messages = notificationRepository.findPrivateMessagesBetweenUsers(userId, otherUserId);

        return messages.stream().map(this::convertToDTO).toList();
    }
}
