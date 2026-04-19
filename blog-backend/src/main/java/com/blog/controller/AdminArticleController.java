package com.blog.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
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
import com.blog.dto.ArticleDTO;
import com.blog.service.ArticleService;
import com.blog.util.JwtUtil;

@RestController
@RequestMapping("/admin/articles")
public class AdminArticleController {
    @Autowired
    private ArticleService articleService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping
    public ApiResponse<Map<String, Object>> getAdminArticles(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "ALL") String status) {
        try {
            /**
             * 管理端文章控制器。
             * 负责文章审核、下架和警告等管理动作。
             */
            Long adminUserId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            Page<ArticleDTO> articles = articleService.getAdminArticles(page, size, adminUserId, status);

            Map<String, Object> result = new HashMap<>();
            result.put("content", articles.getContent());
            result.put("totalPages", articles.getTotalPages());
            result.put("totalElements", articles.getTotalElements());
            result.put("currentPage", page);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{articleId}/approve")
    public ApiResponse<ArticleDTO> approveArticle(
            @PathVariable Long articleId,
            @RequestHeader("Authorization") String token,
            @RequestBody(required = false) Map<String, String> body) {
        try {
            /**
             * 审核通过文章。
             */
            Long adminUserId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            String remark = body == null ? null : body.get("remark");
            return ApiResponse.success(articleService.approveArticle(articleId, adminUserId, remark));
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{articleId}/takedown")
    public ApiResponse<ArticleDTO> takeDownArticle(
            @PathVariable Long articleId,
            @RequestHeader("Authorization") String token,
            @RequestBody(required = false) Map<String, String> body) {
        try {
            /**
             * 将文章下架，并记录下架原因。
             */
            Long adminUserId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            String reason = body == null ? null : body.get("reason");
            return ApiResponse.success(articleService.takeDownArticle(articleId, adminUserId, reason));
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{articleId}/warn")
    public ApiResponse<String> warnAuthor(
            @PathVariable Long articleId,
            @RequestHeader("Authorization") String token,
            @RequestBody(required = false) Map<String, String> body) {
        try {
            /**
             * 向作者发送警告通知，但不改变文章状态。
             */
            Long adminUserId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            String message = body == null ? null : body.get("message");
            articleService.warnAuthor(articleId, adminUserId, message);
            return ApiResponse.success("已向作者发送警告");
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
