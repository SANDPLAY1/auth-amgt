package com.example.authamgt.service.impl;

import com.example.authamgt.service.FileStorageService;
import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service("localFileStorageService")
public class LocalFileStorageServiceImpl implements FileStorageService {
    
    private static final Logger logger = LoggerFactory.getLogger(LocalFileStorageServiceImpl.class);
    
    @Value("${file.upload.path:/tmps}")
    private String uploadPath;
    
    @Value("${file.upload.allowed-types:image/jpeg,image/png,image/gif,application/pdf,text/plain}")
    private String allowedTypes;
    
    @Value("${file.upload.max-size:10485760}")
    private long maxSize;
    
    private Set<String> allowedTypeSet;
    private SecureRandom random = new SecureRandom();
    
    @PostConstruct
    public void init() {
        // 初始化允许的文件类型集合
        allowedTypeSet = new HashSet<>(Arrays.asList(allowedTypes.split(",")));
        // 创建上传目录
        try {
            Files.createDirectories(Paths.get(uploadPath));
            logger.info("文件上传目录已创建: {}", uploadPath);
        } catch (IOException e) {
            logger.error("创建上传目录失败", e);
        }
    }
    
    @Override
    public Map<String, Object> uploadFile(MultipartFile file, String folder) throws IOException {
        // 安全检查
        if (file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }
        
        if (!validateFileType(file)) {
            throw new IllegalArgumentException("不支持的文件类型");
        }
        
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("文件大小超出限制");
        }
        
        // 生成安全文件名
        String secureFileName = generateSecureFileName(file.getOriginalFilename());
        String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String fullPath = folder == null ? datePath : folder + "/" + datePath;
        
        Path uploadDir = Paths.get(uploadPath, fullPath);
        Files.createDirectories(uploadDir);
        
        Path filePath = uploadDir.resolve(secureFileName);
        file.transferTo(filePath);
        
        // 返回文件信息
        Map<String, Object> result = new HashMap<>();
        result.put("fileName", secureFileName);
        result.put("originalName", file.getOriginalFilename());
        result.put("size", file.getSize());
        result.put("contentType", file.getContentType());
        result.put("filePath", filePath.toString());
        result.put("fileKey", fullPath + "/" + secureFileName);
        result.put("url", "/files/" + fullPath + "/" + secureFileName);
        result.put("uploadTime", LocalDateTime.now());
        
        logger.info("文件上传成功: {} -> {}", file.getOriginalFilename(), filePath);
        return result;
    }
    
    @Override
    public boolean deleteFile(String fileKey) {
        try {
            Path filePath = Paths.get(uploadPath, fileKey);
            boolean deleted = Files.deleteIfExists(filePath);
            if (deleted) {
                logger.info("文件删除成功: {}", fileKey);
            }
            return deleted;
        } catch (IOException e) {
            logger.error("删除文件失败: {}", fileKey, e);
            return false;
        }
    }
    
    @Override
    public String generateSecureFileName(String originalFilename) {
        String extension = FilenameUtils.getExtension(originalFilename);
        String baseName = FilenameUtils.getBaseName(originalFilename);
        
        // 生成随机前缀防止冲突
        String randomPrefix = String.format("%08x", random.nextInt());
        String timestamp = String.valueOf(System.currentTimeMillis());
        
        // 限制原始文件名长度
        if (baseName.length() > 50) {
            baseName = baseName.substring(0, 50);
        }
        
        return randomPrefix + "_" + timestamp + "_" + baseName + "." + extension;
    }
    
    @Override
    public boolean validateFileType(MultipartFile file) {
        String contentType = file.getContentType();
        return contentType != null && allowedTypeSet.contains(contentType.toLowerCase());
    }
    
    @Override
    public String getFileUrl(String fileKey) {
        return "/files/" + fileKey;
    }
}