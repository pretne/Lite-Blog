package com.blog.controller;

import com.blog.dto.ApiResponse;
import com.blog.dto.UserDTO;
import com.blog.service.UserFollowService;
import com.blog.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/follows")
public class UserFollowController {
    @Autowired
    private UserFollowService userFollowService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/user/{userId}")
    public ApiResponse<String> followUser(
            @PathVariable Long userId,
            @RequestHeader("Authorization") String token) {
        try {
            Long followerId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            userFollowService.followUser(followerId, userId);
            return ApiResponse.success("关注成功");
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/user/{userId}")
    public ApiResponse<String> unfollowUser(
            @PathVariable Long userId,
            @RequestHeader("Authorization") String token) {
        try {
            Long followerId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            userFollowService.unfollowUser(followerId, userId);
            return ApiResponse.success("取消关注成功");
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/user/{userId}/status")
    public ApiResponse<Map<String, Object>> getFollowStatus(
            @PathVariable Long userId,
            @RequestHeader(value = "Authorization", required = false) String token) {
        try {
            Map<String, Object> result = new HashMap<>();
            result.put("followerCount", userFollowService.getFollowerCount(userId));
            result.put("followingCount", userFollowService.getFollowingCount(userId));
            
            if (token != null && !token.isEmpty()) {
                Long currentUserId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
                result.put("isFollowing", userFollowService.isFollowing(currentUserId, userId));
            } else {
                result.put("isFollowing", false);
            }
            
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/followers")
    public ApiResponse<Map<String, Object>> getMyFollowers(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            Pageable pageable = PageRequest.of(page, size);
            Page<UserDTO> followers = userFollowService.getFollowers(userId, pageable);
            
            Map<String, Object> result = new HashMap<>();
            result.put("content", followers.getContent());
            result.put("totalPages", followers.getTotalPages());
            result.put("totalElements", followers.getTotalElements());
            result.put("currentPage", page);
            
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/user/{userId}/followers")
    public ApiResponse<Map<String, Object>> getUserFollowers(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<UserDTO> followers = userFollowService.getFollowers(userId, pageable);

            Map<String, Object> result = new HashMap<>();
            result.put("content", followers.getContent());
            result.put("totalPages", followers.getTotalPages());
            result.put("totalElements", followers.getTotalElements());
            result.put("currentPage", page);

            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/following")
    public ApiResponse<Map<String, Object>> getMyFollowing(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            Pageable pageable = PageRequest.of(page, size);
            Page<UserDTO> following = userFollowService.getFollowing(userId, pageable);
            
            Map<String, Object> result = new HashMap<>();
            result.put("content", following.getContent());
            result.put("totalPages", following.getTotalPages());
            result.put("totalElements", following.getTotalElements());
            result.put("currentPage", page);
            
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/user/{userId}/following")
    public ApiResponse<Map<String, Object>> getUserFollowing(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<UserDTO> following = userFollowService.getFollowing(userId, pageable);

            Map<String, Object> result = new HashMap<>();
            result.put("content", following.getContent());
            result.put("totalPages", following.getTotalPages());
            result.put("totalElements", following.getTotalElements());
            result.put("currentPage", page);

            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
