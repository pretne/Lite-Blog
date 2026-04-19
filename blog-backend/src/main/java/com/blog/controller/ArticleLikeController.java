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
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.blog.dto.ApiResponse;
import com.blog.dto.ArticleDTO;
import com.blog.service.ArticleLikeService;
import com.blog.util.JwtUtil;

@RestController
@RequestMapping("/likes")
public class ArticleLikeController {
    @Autowired
    private ArticleLikeService articleLikeService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/article/{articleId}")
    public ApiResponse<String> likeArticle(
            @PathVariable Long articleId,
            @RequestHeader("Authorization") String token) {
        try {
            /**
             * 给文章点赞。
             */
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            articleLikeService.likeArticle(userId, articleId);
            return ApiResponse.success("点赞成功");
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/article/{articleId}")
    public ApiResponse<String> unlikeArticle(
            @PathVariable Long articleId,
            @RequestHeader("Authorization") String token) {
        try {
            /**
             * 取消文章点赞。
             */
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            articleLikeService.unlikeArticle(userId, articleId);
            return ApiResponse.success("取消点赞成功");
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/article/{articleId}/status")
    public ApiResponse<Map<String, Object>> getLikeStatus(
            @PathVariable Long articleId,
            @RequestHeader(value = "Authorization", required = false) String token) {
        try {
            /**
             * 获取文章点赞数，以及当前用户是否已经点赞。
             */
            Map<String, Object> result = new HashMap<>();
            result.put("count", articleLikeService.getLikeCount(articleId));
            
            if (token != null && !token.isEmpty()) {
                Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
                result.put("isLiked", articleLikeService.isLiked(userId, articleId));
            } else {
                result.put("isLiked", false);
            }
            
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/my")
    public ApiResponse<Map<String, Object>> getMyLikes(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            /**
             * 获取当前登录用户点赞过的文章列表。
             */
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            Pageable pageable = PageRequest.of(page, size);
            Page<ArticleDTO> likes = articleLikeService.getUserLikedArticles(userId, pageable);
            
            Map<String, Object> result = new HashMap<>();
            result.put("content", likes.getContent());
            result.put("totalPages", likes.getTotalPages());
            result.put("totalElements", likes.getTotalElements());
            result.put("currentPage", page);
            
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    public ApiResponse<Map<String, Object>> getUserLikes(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            /**
             * 获取指定用户点赞过的文章列表。
             */
            Pageable pageable = PageRequest.of(page, size);
            Page<ArticleDTO> likes = articleLikeService.getUserLikedArticles(userId, pageable);

            Map<String, Object> result = new HashMap<>();
            result.put("content", likes.getContent());
            result.put("totalPages", likes.getTotalPages());
            result.put("totalElements", likes.getTotalElements());
            result.put("currentPage", page);

            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
