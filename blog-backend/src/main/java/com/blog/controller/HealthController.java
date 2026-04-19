package com.blog.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
/**
 * 健康检查控制器。
 * 用于快速判断后端服务是否启动成功。
 */
public class HealthController {

    /**
     * 服务根路径响应。
     */
    @GetMapping("/")
    public Map<String, Object> home() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "ok");
        result.put("message", "Blog backend is running");
        return result;
    }
}