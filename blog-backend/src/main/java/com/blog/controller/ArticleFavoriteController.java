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
import com.blog.service.ArticleFavoriteService;
import com.blog.util.JwtUtil;

@RestController
@RequestMapping("/favorites")
public class ArticleFavoriteController {
    @Autowired
    private ArticleFavoriteService articleFavoriteService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/article/{articleId}")
    public ApiResponse<String> favoriteArticle(
            @PathVariable Long articleId,
            @RequestHeader("Authorization") String token) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            articleFavoriteService.favoriteArticle(userId, articleId);
            return ApiResponse.success("收藏成功");
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/article/{articleId}")
    public ApiResponse<String> unfavoriteArticle(
            @PathVariable Long articleId,
            @RequestHeader("Authorization") String token) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            articleFavoriteService.unfavoriteArticle(userId, articleId);
            return ApiResponse.success("取消收藏成功");
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/article/{articleId}/status")
    public ApiResponse<Map<String, Object>> getFavoriteStatus(
            @PathVariable Long articleId,
            @RequestHeader(value = "Authorization", required = false) String token) {
        try {
            Map<String, Object> result = new HashMap<>();
            result.put("count", articleFavoriteService.getFavoriteCount(articleId));
            
            if (token != null && !token.isEmpty()) {
                Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
                result.put("isFavorited", articleFavoriteService.isFavorited(userId, articleId));
            } else {
                result.put("isFavorited", false);
            }
            
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/my")
    public ApiResponse<Map<String, Object>> getMyFavorites(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            Pageable pageable = PageRequest.of(page, size);
            Page<ArticleDTO> favorites = articleFavoriteService.getUserFavorites(userId, pageable);
            
            Map<String, Object> result = new HashMap<>();
            result.put("content", favorites.getContent());
            result.put("totalPages", favorites.getTotalPages());
            result.put("totalElements", favorites.getTotalElements());
            result.put("currentPage", page);
            
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    public ApiResponse<Map<String, Object>> getUserFavorites(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<ArticleDTO> favorites = articleFavoriteService.getUserFavorites(userId, pageable);

            Map<String, Object> result = new HashMap<>();
            result.put("content", favorites.getContent());
            result.put("totalPages", favorites.getTotalPages());
            result.put("totalElements", favorites.getTotalElements());
            result.put("currentPage", page);

            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
