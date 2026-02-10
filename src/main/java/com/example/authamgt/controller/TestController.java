package com.example.authamgt.controller;

import com.example.authamgt.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试控制器 - 演示数据库和Redis功能
 */
@Controller
@RequestMapping("/api/test")
public class TestController {

    @Autowired
    private UserService userService;

    /**
     * 测试数据库连接
     */
    @GetMapping("/db")
    @ResponseBody
    public Map<String, Object> testDatabase() {
        Map<String, Object> result = new HashMap<>();
        try {
            // 尝试查询用户表
            Map<String, Object> user = userService.getUserByUsername("testuser");
            result.put("success", true);
            result.put("message", "数据库连接成功");
            result.put("data", user);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "数据库连接失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 测试Redis连接
     */
    @GetMapping("/redis")
    @ResponseBody
    public Map<String, Object> testRedis() {
        Map<String, Object> result = new HashMap<>();
        try {
            // 测试Redis基本操作
            String testKey = "test:key";
            String testValue = "Hello Redis!";
            
            // 设置值
            userService.getStringRedisTemplate().opsForValue().set(testKey, testValue);
            
            // 获取值
            String retrievedValue = userService.getStringRedisTemplate().opsForValue().get(testKey);
            
            // 删除测试键
            userService.getStringRedisTemplate().delete(testKey);
            
            result.put("success", true);
            result.put("message", "Redis连接成功");
            result.put("setValue", testValue);
            result.put("getValue", retrievedValue);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Redis连接失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 测试用户查询（带缓存）
     */
    @GetMapping("/user/{username}")
    @ResponseBody
    public Map<String, Object> testUserQuery(@PathVariable String username) {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> user = userService.getUserByUsername(username);
            result.put("success", true);
            result.put("data", user);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }
        return result;
    }

    // 添加getter方法以便TestController可以访问StringRedisTemplate
    public org.springframework.data.redis.core.StringRedisTemplate getStringRedisTemplate() {
        return userService.getStringRedisTemplate();
    }
}