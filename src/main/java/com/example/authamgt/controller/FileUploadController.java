package com.example.authamgt.controller;

import com.example.authamgt.service.FileStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
public class FileUploadController {
    
    private static final Logger logger = LoggerFactory.getLogger(FileUploadController.class);
    
    @Autowired
    @Qualifier("localFileStorageService")
    private FileStorageService localFileStorageService;
    
    @Autowired
    @Qualifier("minioFileStorageService")
    private FileStorageService minioFileStorageService;
    
    @Value("${file.storage.type:minio}")
    private String storageType;
    
    /**
     * 获取当前配置的存储服务
     */
    private FileStorageService getCurrentStorageService() {
        if ("minio".equalsIgnoreCase(storageType)) {
            return minioFileStorageService;
        }
        return localFileStorageService;
    }
    
    /**
     * 文件上传接口
     */
    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "folder", defaultValue = "") String folder,
            HttpServletRequest request) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 记录上传信息
            logger.info("收到文件上传请求 - 用户IP: {}, 文件名: {}, 大小: {} bytes", 
                       getClientIP(request), file.getOriginalFilename(), file.getSize());
            
            Map<String, Object> result = getCurrentStorageService().uploadFile(file, folder);
            
            response.put("success", true);
            response.put("data", result);
            response.put("message", "文件上传成功");
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            logger.warn("文件上传参数错误: {}", e.getMessage());
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
            
        } catch (Exception e) {
            logger.error("文件上传失败", e);
            response.put("success", false);
            response.put("message", "文件上传失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 批量文件上传
     */
    @PostMapping("/batch")
    public ResponseEntity<Map<String, Object>> uploadBatchFiles(
            @RequestParam("files") MultipartFile[] files,
            @RequestParam(value = "folder", defaultValue = "") String folder,
            HttpServletRequest request) {
        
        Map<String, Object> response = new HashMap<>();
        Map<String, Object> results = new HashMap<>();
        int successCount = 0;
        int failCount = 0;
        
        for (MultipartFile file : files) {
            try {
                if (!file.isEmpty()) {
                    Map<String, Object> result = getCurrentStorageService().uploadFile(file, folder);
                    results.put(file.getOriginalFilename(), result);
                    successCount++;
                }
            } catch (Exception e) {
                logger.error("批量上传单个文件失败: {}", file.getOriginalFilename(), e);
                results.put(file.getOriginalFilename(), "上传失败: " + e.getMessage());
                failCount++;
            }
        }
        
        response.put("success", true);
        response.put("data", results);
        Map<String, Object> summary = new HashMap<>();
        summary.put("success", successCount);
        summary.put("failed", failCount);
        summary.put("total", files.length);
        response.put("summary", summary);
        response.put("message", String.format("批量上传完成: 成功%d个, 失败%d个", successCount, failCount));
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 删除文件
     */
    @DeleteMapping("/{fileKey}")
    public ResponseEntity<Map<String, Object>> deleteFile(@PathVariable String fileKey) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean deleted = getCurrentStorageService().deleteFile(fileKey);
            if (deleted) {
                response.put("success", true);
                response.put("message", "文件删除成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "文件不存在或删除失败");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.error("删除文件失败: {}", fileKey, e);
            response.put("success", false);
            response.put("message", "删除文件失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 获取文件信息
     */
    @GetMapping("/info/{fileKey}")
    public ResponseEntity<Map<String, Object>> getFileInfo(@PathVariable String fileKey) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String url = getCurrentStorageService().getFileUrl(fileKey);
            response.put("success", true);
            Map<String, Object> data = new HashMap<>();
            data.put("fileKey", fileKey);
            data.put("url", url);
            response.put("data", data);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取文件信息失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 获取客户端真实IP
     */
    private String getClientIP(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }
}