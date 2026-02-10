package com.example.authamgt;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = {
    "classpath:spring/spring-redis.xml"
})
public class RedisConnectionTest {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Test
    public void testRedisConnection() {
        try {
            // 测试连接
            stringRedisTemplate.opsForValue().set("test_key", "test_value");
            String value = stringRedisTemplate.opsForValue().get("test_key");
            
            System.out.println("Redis连接测试成功!");
            System.out.println("设置的值: " + value);
            
            // 清理测试数据
            stringRedisTemplate.delete("test_key");
            
        } catch (Exception e) {
            System.err.println("Redis连接测试失败: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}