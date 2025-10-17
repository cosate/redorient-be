package com.redorient.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 搜索控制器
 * 
 * @author redorient
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/search")
@CrossOrigin(origins = "*", allowedHeaders = "*", allowCredentials = "false") // 允许跨域访问
public class SearchController {
    
    @Autowired
    private StringRedisTemplate redisTemplate;
    
    /**
     * 搜索接口
     * 
     * @param keyword 搜索关键词
     * @return 搜索结果
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> search(@RequestParam(value = "keyword", required = false) String keyword) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 记录访问时间到 Redis
            String currentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            redisTemplate.opsForValue().set("last_search_time", currentTime);
            
            // 如果有搜索关键词，也记录到 Redis
            if (keyword != null && !keyword.trim().isEmpty()) {
                redisTemplate.opsForValue().set("last_search_keyword", keyword);
                response.put("keyword", keyword);
                response.put("message", "Hello World! 你搜索了: " + keyword);
            } else {
                response.put("message", "Hello World! 欢迎使用搜索功能");
            }
            
            response.put("timestamp", currentTime);
            response.put("status", "success");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "服务暂时不可用: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * POST 方式的搜索接口
     * 
     * @param requestBody 请求体
     * @return 搜索结果
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> searchPost(@RequestBody(required = false) Map<String, Object> requestBody) {
        String keyword = null;
        if (requestBody != null) {
            keyword = (String) requestBody.get("keyword");
        }
        
        return search(keyword);
    }
    
    /**
     * 健康检查接口
     * 
     * @return 服务状态
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 测试 Redis 连接
            String testKey = "health_check_" + System.currentTimeMillis();
            redisTemplate.opsForValue().set(testKey, "ok");
            String testValue = redisTemplate.opsForValue().get(testKey);
            redisTemplate.delete(testKey);
            
            response.put("status", "healthy");
            response.put("redis", "ok".equals(testValue) ? "connected" : "disconnected");
            response.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "unhealthy");
            response.put("error", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}