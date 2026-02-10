package com.example.authamgt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 用户服务类 - 演示数据库和Redis的使用
 */
@Service
public class UserService {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    
    /**
     * 根据用户名查询用户信息
     */
    public Map<String, Object> getUserByUsername(String username) {
        // 先从Redis缓存中查找
        String cacheKey = "user:username:" + username;
        String cachedUser = stringRedisTemplate.opsForValue().get(cacheKey);
        
        if (cachedUser != null) {
            // 如果缓存中有数据，直接返回（这里简化处理）
            System.out.println("从Redis缓存获取用户信息");
            Map<String, Object> stringObjectMap = new java.util.HashMap<>();
            stringObjectMap.put("username", username);
            stringObjectMap.put("fromCache", true);
            return stringObjectMap;
        }
        
        // 缓存中没有，则查询数据库
        String sql = "SELECT id, username, email, created_at FROM users WHERE username = ?";
        List<Map<String, Object>> users = jdbcTemplate.queryForList(sql, username);
        
        if (!users.isEmpty()) {
            Map<String, Object> user = users.get(0);
            // 将结果存入Redis缓存，设置过期时间为30分钟
            stringRedisTemplate.opsForValue().set(cacheKey, username, 30, TimeUnit.MINUTES);
            System.out.println("从数据库获取用户信息并缓存到Redis");
            return user;
        }
        
        return null;
    }
    
    /**
     * 创建用户
     */
    public boolean createUser(String username, String email, String password) {
        String sql = "INSERT INTO users (username, email, password, created_at) VALUES (?, ?, ?, NOW())";
        int result = jdbcTemplate.update(sql, username, email, password);
        
        // 清除相关缓存
        if (result > 0) {
            stringRedisTemplate.delete("user:username:" + username);
            return true;
        }
        return false;
    }
    
    /**
     * 删除用户缓存
     */
    public void clearUserCache(String username) {
        stringRedisTemplate.delete("user:username:" + username);
    }
    
    /**
     * 获取StringRedisTemplate实例
     */
    public StringRedisTemplate getStringRedisTemplate() {
        return stringRedisTemplate;
    }
}