package com.blog.controller;

import com.blog.dto.ApiResponse;
import com.blog.dto.ArticleDTO;
import com.blog.entity.User;
import com.blog.repository.UserRepository;
import com.blog.service.ArticleService;
import com.blog.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;
import java.util.Base64;

@RestController
@RequestMapping("/users")
public class UserController {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ArticleService articleService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> getCurrentUser(
            @RequestHeader("Authorization") String token) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            Map<String, Object> result = new HashMap<>();
            result.put("userId", user.getId());
            result.put("username", user.getUsername());
            result.put("nickName", user.getNickName());
            result.put("email", user.getEmail());
            result.put("avatar", user.getAvatar());
            result.put("bio", user.getBio());
            result.put("role", user.getRole());
            result.put("createdAt", user.getCreatedAt());
            
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{userId}")
    public ApiResponse<Map<String, Object>> getUserById(@PathVariable Long userId) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            Map<String, Object> result = new HashMap<>();
            result.put("userId", user.getId());
            result.put("username", user.getUsername());
            result.put("nickName", user.getNickName());
            result.put("avatar", user.getAvatar());
            result.put("bio", user.getBio());
            result.put("role", user.getRole());
            result.put("createdAt", user.getCreatedAt());

            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/me")
    public ApiResponse<String> updateCurrentUser(
            @RequestHeader("Authorization") String token,
            @RequestBody Map<String, String> updates) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            if (updates.containsKey("nickName")) {
                user.setNickName(updates.get("nickName"));
            }
            if (updates.containsKey("email")) {
                user.setEmail(updates.get("email"));
            }
            if (updates.containsKey("avatar")) {
                user.setAvatar(updates.get("avatar"));
            }
            if (updates.containsKey("bio")) {
                user.setBio(updates.get("bio"));
            }
            
            userRepository.save(user);
            return ApiResponse.success("更新成功");
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<Map<String, Object>> uploadAvatar(
            @RequestHeader("Authorization") String token,
            @RequestPart("avatar") MultipartFile avatarFile) {
        try {
            if (avatarFile == null || avatarFile.isEmpty()) {
                return ApiResponse.error("头像不能为空");
            }

            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            String contentType = avatarFile.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return ApiResponse.error("只支持图片格式");
            }

            String base64 = Base64.getEncoder().encodeToString(avatarFile.getBytes());
            String dataUrl = "data:" + contentType + ";base64," + base64;
            user.setAvatar(dataUrl);
            userRepository.save(user);

            Map<String, Object> result = new HashMap<>();
            result.put("avatar", user.getAvatar());
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/me/articles")
    public ApiResponse<Map<String, Object>> getMyArticles(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            Pageable pageable = PageRequest.of(page, size);
            Page<ArticleDTO> articles = articleService.getArticlesByAuthor(userId, pageable);
            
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
}
