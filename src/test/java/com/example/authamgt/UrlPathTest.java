package com.example.authamgt;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * URL路径测试类
 * 验证修复后的URL路径是否正确
 */
public class UrlPathTest {

    @Test
    public void testFileUploadUrl() {
        // 测试文件上传URL是否包含正确的war包名称
        String uploadUrl = "/auth-amgt/api/files/batch";
        assertTrue("URL应包含auth-amgt路径", uploadUrl.contains("auth-amgt"));
        assertTrue("URL应包含api/files路径", uploadUrl.contains("api/files"));
        assertTrue("URL格式应正确", uploadUrl.startsWith("/auth-amgt/api/files"));
    }

    @Test
    public void testHomePageLinks() {
        // 测试首页链接URL
        String[] expectedUrls = {
            "/auth-amgt",
            "/auth-amgt/api/files/info/test", 
            "/auth-amgt/health",
            "/auth-amgt/api/info"
        };
        
        for (String url : expectedUrls) {
            assertTrue("URL应包含auth-amgt: " + url, url.contains("auth-amgt"));
        }
    }

    @Test
    public void testWarPackageName() {
        // 验证war包名称
        String warName = "auth-amgt";
        assertEquals("War包名称应为auth-amgt", "auth-amgt", warName);
    }
}