package com.blog.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.blog.dto.ApiResponse;
import com.blog.dto.ArticleDTO;
import com.blog.service.ArticleImageService;
import com.blog.service.ArticleService;
import com.blog.util.JwtUtil;

@RestController
@RequestMapping("/articles")
public class ArticleController {
    @Autowired
    private ArticleService articleService;

    @Autowired
    private ArticleImageService articleImageService;

    @Autowired
    private JwtUtil jwtUtil;
/**
 * 文章控制器。
 * 提供文章列表、详情、搜索、创建、编辑、删除和图片读取等接口。
 */

    @GetMapping
    public ApiResponse<Map<String, Object>> getAllArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(value = "tag", required = false) String tag) {
        try {
            Page<ArticleDTO> articles = (tag == null || tag.isBlank())
                    ? articleService.getAllArticles(page, size)
                    : articleService.getArticlesByTag(tag, page, size);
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

    /**
     * 获取文章详情，并将当前访问者身份传给服务层用于可见性判断。
     */
    @GetMapping("/{id}")
    public ApiResponse<ArticleDTO> getArticle(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String token) {
        try {
            Long requesterId = getRequesterId(token);
            ArticleDTO article = articleService.getArticleById(id, requesterId);
            return ApiResponse.success(article);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取某个用户的文章列表。
     * 作者本人和管理员可看到更完整的内容集合。
     */
    @GetMapping("/user/{userId}")
    public ApiResponse<Map<String, Object>> getUserArticles(
            @PathVariable Long userId,
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Long requesterId = getRequesterId(token);
            Page<ArticleDTO> articles = articleService.getUserArticles(userId, requesterId, page, size);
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

    /**
     * 从 Authorization 头中解析当前请求者的用户 ID。
     * 没有 token 时返回 null，供公开接口使用。
     */
    private Long getRequesterId(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        String normalized = token.replace("Bearer ", "").trim();
        if (normalized.isEmpty()) {
            return null;
        }
        return jwtUtil.getUserIdFromToken(normalized);
    }

    /**
     * 按关键词搜索文章标题、正文和摘要。
     */
    @GetMapping("/search")
    public ApiResponse<Map<String, Object>> searchArticles(
            @RequestParam("keyword") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return ApiResponse.error("搜索关键词不能为空");
            }
            Page<ArticleDTO> articles = articleService.searchArticles(keyword.trim(), page, size);
            Map<String, Object> result = new HashMap<>();
            result.put("content", articles.getContent());
            result.put("totalPages", articles.getTotalPages());
            result.put("totalElements", articles.getTotalElements());
            result.put("currentPage", page);
            result.put("keyword", keyword);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 以 JSON 方式创建文章。
     * tags 支持数组或逗号分隔字符串。
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ArticleDTO> createArticle(
            @RequestHeader("Authorization") String token,
            @RequestBody Map<String, Object> request) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            java.util.List<String> tags = parseTags(request.get("tags"));
            ArticleDTO article = articleService.createArticle(
                    userId,
                    request.get("title") == null ? null : request.get("title").toString(),
                    request.get("content") == null ? null : request.get("content").toString(),
                    request.get("summary") == null ? null : request.get("summary").toString(),
                    tags
            );
            return ApiResponse.success(article);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 以表单加文件方式创建文章，适合包含图片上传的场景。
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<ArticleDTO> createArticleWithImages(
            @RequestHeader("Authorization") String token,
            @RequestParam("title") String title,
            @RequestParam(value = "content", required = false) String content,
            @RequestParam(value = "summary", required = false) String summary,
            @RequestParam(value = "tags", required = false) String tags,
            @RequestPart(value = "images", required = false) java.util.List<MultipartFile> images) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            ArticleDTO article = articleService.createArticleWithImages(
                    userId,
                    title,
                    content,
                    summary,
                    images,
                    parseTags(tags)
            );
            return ApiResponse.success(article);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 编辑文章，只允许作者本人执行。
     */
    @PutMapping("/{id}")
    public ApiResponse<ArticleDTO> updateArticle(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token,
            @RequestBody Map<String, String> request) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            ArticleDTO article = articleService.updateArticle(
                    id,
                    userId,
                    request.get("title"),
                    request.get("content"),
                    request.get("summary")
            );
            return ApiResponse.success(article);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 删除文章，只允许作者本人执行。
     */
    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteArticle(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            articleService.deleteArticle(id, userId);
            return ApiResponse.success("删除成功");
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 按图片 ID 读取文章图片二进制数据。
     */
    @GetMapping("/images/{imageId}")
    public ResponseEntity<byte[]> getImage(@PathVariable Long imageId) {
        var image = articleImageService.getImage(imageId);
        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        if (image.getContentType() != null && !image.getContentType().isBlank()) {
            mediaType = MediaType.parseMediaType(image.getContentType());
        }
        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(image.getData());
    }

    /**
     * 统一解析标签输入，兼容数组和逗号分隔字符串两种格式。
     */
    private java.util.List<String> parseTags(Object tags) {
        if (tags == null) {
            return java.util.Collections.emptyList();
        }

        if (tags instanceof java.util.List) {
            java.util.List<?> list = (java.util.List<?>) tags;
            java.util.List<String> result = new java.util.ArrayList<>();
            for (Object item : list) {
                if (item != null) {
                    String name = item.toString().trim();
                    if (!name.isEmpty()) {
                        result.add(name);
                    }
                }
            }
            return result;
        }

        String raw = tags.toString().trim();
        if (raw.isEmpty()) {
            return java.util.Collections.emptyList();
        }

        String[] parts = raw.split(",");
        java.util.List<String> result = new java.util.ArrayList<>();
        for (String part : parts) {
            String name = part.trim();
            if (!name.isEmpty()) {
                result.add(name);
            }
        }
        return result;
    }
}
