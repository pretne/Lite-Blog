package com.blog.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.blog.constant.RedisKeyConstant;
import com.blog.dto.ApiResponse;
import com.blog.repository.TagRepository;
import com.blog.util.RedisUtil;

@RestController
@RequestMapping("/tags")
/**
 * 标签控制器。
 * 仅提供标签列表查询，结果会优先走 Redis 缓存。
 */
public class TagController {
    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private RedisUtil redisUtil;

    /**
     * 获取全部标签名称。
     * 缓存未命中时回源数据库，再写回缓存。
     */
    @GetMapping
    @SuppressWarnings("unchecked")
    public ApiResponse<List<String>> getAllTags() {
        try {
            // 先从缓存中获取
            String cacheKey = RedisKeyConstant.TAG_LIST;
            Object cached = redisUtil.get(cacheKey);
            if (cached != null) {
                return ApiResponse.success((List<String>) cached);
            }

            // 缓存未命中，从数据库查询
            List<String> tags = tagRepository.findAllByOrderByNameAsc()
                    .stream()
                    .map(tag -> tag.getName())
                    .toList();
            
            // 存入缓存
            redisUtil.set(cacheKey, tags, RedisKeyConstant.TAG_LIST_EXPIRE);
            
            return ApiResponse.success(tags);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
