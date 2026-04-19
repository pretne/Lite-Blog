package com.blog.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.blog.entity.Notification;

@Repository
/**
 * 通知仓储。
 * 提供用户通知、未读通知和私信消息相关查询。
 */
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    Page<Notification> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    
    List<Notification> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(Long userId);
    
    long countByUserIdAndIsReadFalse(Long userId);
    
    // 查询与某个用户的所有私信（包括发出和接收）
    @Query("SELECT n FROM Notification n WHERE n.type = 'private_message' AND " +
           "((n.user.id = :userId AND n.actor.id = :otherUserId) OR " +
           "(n.user.id = :otherUserId AND n.actor.id = :userId)) " +
           "ORDER BY n.createdAt DESC")
    List<Notification> findPrivateMessagesBetweenUsers(@Param("userId") Long userId, 
                                                       @Param("otherUserId") Long otherUserId);
    
    // 查询用户所有私信（仅接收到的）
       @Query("SELECT n FROM Notification n WHERE (n.user.id = :userId OR n.actor.id = :userId) AND n.type = 'private_message' " +
           "ORDER BY n.createdAt DESC")
    List<Notification> findPrivateMessagesByUserId(@Param("userId") Long userId);
}
