package com.blog.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.blog.dto.ApiResponse;
import com.blog.dto.ConversationDTO;
import com.blog.dto.NotificationDTO;
import com.blog.dto.PrivateMessageRequest;
import com.blog.service.NotificationService;
import com.blog.util.JwtUtil;

@RestController
@RequestMapping("/notifications")
public class NotificationController {
    @Autowired
    private NotificationService notificationService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping
    public ApiResponse<Map<String, Object>> getNotifications(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            Pageable pageable = PageRequest.of(page, size);
            Page<NotificationDTO> notifications = notificationService.getUserNotifications(userId, pageable);

            Map<String, Object> result = new HashMap<>();
            result.put("content", notifications.getContent());
            result.put("totalPages", notifications.getTotalPages());
            result.put("totalElements", notifications.getTotalElements());
            result.put("currentPage", page);

            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/unread")
    public ApiResponse<List<NotificationDTO>> getUnreadNotifications(
            @RequestHeader("Authorization") String token) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            List<NotificationDTO> notifications = notificationService.getUnreadNotifications(userId);
            return ApiResponse.success(notifications);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/unread-count")
    public ApiResponse<Long> getUnreadCount(
            @RequestHeader("Authorization") String token) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            long count = notificationService.getUnreadCount(userId);
            return ApiResponse.success(count);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{notificationId}/read")
    public ApiResponse<String> markAsRead(
            @PathVariable Long notificationId,
            @RequestHeader("Authorization") String token) {
        try {
            jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            notificationService.markAsRead(notificationId);
            return ApiResponse.success("标记为已读");
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/read-all")
    public ApiResponse<String> markAllAsRead(
            @RequestHeader("Authorization") String token) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            notificationService.markAllAsRead(userId);
            return ApiResponse.success("全部标记为已读");
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/private-message")
    public ApiResponse<String> sendPrivateMessage(
            @RequestHeader("Authorization") String token,
            @RequestBody PrivateMessageRequest request) {
        try {
            Long senderId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            if (request == null || request.getReceiverId() == null) {
                return ApiResponse.error("接收方用户不能为空");
            }
            notificationService.createPrivateMessage(request.getReceiverId(), senderId, request.getContent());
            return ApiResponse.success("私信发送成功");
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/conversations")
    public ApiResponse<List<ConversationDTO>> getConversations(
            @RequestHeader("Authorization") String token) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            List<ConversationDTO> conversations = notificationService.getConversations(userId);
            return ApiResponse.success(conversations);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/messages/{otherUserId}")
    public ApiResponse<List<NotificationDTO>> getMessagesWithUser(
            @PathVariable Long otherUserId,
            @RequestHeader("Authorization") String token) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            List<NotificationDTO> messages = notificationService.getMessagesWithUser(userId, otherUserId);
            return ApiResponse.success(messages);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
