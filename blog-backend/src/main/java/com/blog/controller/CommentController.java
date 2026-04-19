package com.blog.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.blog.dto.ApiResponse;
import com.blog.dto.CommentDTO;
import com.blog.service.CommentLikeService;
import com.blog.service.CommentService;
import com.blog.util.JwtUtil;

@RestController
@RequestMapping("/comments")
public class CommentController {
    @Autowired
    private CommentService commentService;

    @Autowired
    private CommentLikeService commentLikeService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping
    public ApiResponse<CommentDTO> createComment(
            @RequestHeader("Authorization") String token,
            @RequestParam Long articleId,
            @RequestBody Map<String, Object> request) {
        try {
            /**
             * 在文章下创建评论，支持 parentId 实现回复。
             */
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            String content = request.get("content") == null ? null : request.get("content").toString();
            Object parentObj = request.get("parentId");
            Long parentId = parentObj == null ? null : Long.valueOf(parentObj.toString());
            CommentDTO comment = commentService.createComment(articleId, userId, content, parentId);
            return ApiResponse.success(comment);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/article/{articleId}")
    public ApiResponse<Map<String, Object>> getCommentsByArticle(
            @PathVariable Long articleId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestHeader(value = "Authorization", required = false) String token) {
        try {
            /**
             * 获取文章下的评论列表。
             * viewerId 用于返回每条评论的点赞状态。
             */
            Pageable pageable = PageRequest.of(page, size);
            Long viewerId = null;
            if (token != null && token.startsWith("Bearer ")) {
                viewerId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            }
            Page<CommentDTO> comments = commentService.getCommentsByArticle(articleId, pageable, viewerId);
            Map<String, Object> result = new HashMap<>();
            result.put("content", comments.getContent());
            result.put("totalPages", comments.getTotalPages());
            result.put("totalElements", comments.getTotalElements());
            result.put("currentPage", page);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    public ApiResponse<Map<String, Object>> getCommentsByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            /**
             * 获取某个用户发布过的评论列表。
             */
            Pageable pageable = PageRequest.of(page, size);
            Page<CommentDTO> comments = commentService.getCommentsByUser(userId, pageable);
            Map<String, Object> result = new HashMap<>();
            result.put("content", comments.getContent());
            result.put("totalPages", comments.getTotalPages());
            result.put("totalElements", comments.getTotalElements());
            result.put("currentPage", page);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{commentId}")
    public ApiResponse<String> deleteComment(
            @PathVariable Long commentId,
            @RequestHeader("Authorization") String token) {
        try {
            /**
             * 删除评论，只允许评论作者本人操作。
             */
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            commentService.deleteComment(commentId, userId);
            return ApiResponse.success("评论删除成功");
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{commentId}/like")
    public ApiResponse<String> likeComment(
            @PathVariable Long commentId,
            @RequestHeader("Authorization") String token) {
        try {
            /**
             * 给评论点赞。
             */
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            commentLikeService.likeComment(userId, commentId);
            return ApiResponse.success("点赞成功");
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{commentId}/like")
    public ApiResponse<String> unlikeComment(
            @PathVariable Long commentId,
            @RequestHeader("Authorization") String token) {
        try {
            /**
             * 取消评论点赞。
             */
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            commentLikeService.unlikeComment(userId, commentId);
            return ApiResponse.success("取消点赞成功");
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
