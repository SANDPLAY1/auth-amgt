package com.example.authamgt.service.impl;

import com.example.authamgt.config.MinioConfig;
import com.example.authamgt.service.FileStorageService;
import io.minio.*;
import io.minio.errors.*;
import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service("minioFileStorageService")
public class MinioFileStorageServiceImpl implements FileStorageService {
    
    private static final Logger logger = LoggerFactory.getLogger(MinioFileStorageServiceImpl.class);
    
    @Autowired
    private MinioClient minioClient;
    
    @Autowired
    private MinioConfig minioConfig;
    
    @Value("${minio.endpoint:http://localhost:9000}")
    private String endpoint;
    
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
        
        // 检查并创建bucket
        try {
            String bucketName = minioConfig.getBucketName();
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
                logger.info("MinIO bucket已创建: {}", bucketName);
                
                // 设置bucket策略（公开读取）
                String policy = "{\n" +
                        "  \"Version\": \"2012-10-17\",\n" +
                        "  \"Statement\": [\n" +
                        "    {\n" +
                        "      \"Effect\": \"Allow\",\n" +
                        "      \"Principal\": \"*\",\n" +
                        "      \"Action\": [\"s3:GetObject\"],\n" +
                        "      \"Resource\": [\"arn:aws:s3:::" + bucketName + "/*\"]\n" +
                        "    }\n" +
                        "  ]\n" +
                        "}";
                minioClient.setBucketPolicy(SetBucketPolicyArgs.builder()
                        .bucket(bucketName)
                        .config(policy)
                        .build());
                logger.info("MinIO bucket策略已设置");
            } else {
                logger.info("MinIO bucket已存在: {}", bucketName);
            }
        } catch (Exception e) {
            logger.error("初始化MinIO失败", e);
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
        
        String bucketName = minioConfig.getBucketName();
        String secureFileName = generateSecureFileName(file.getOriginalFilename());
        String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String objectName = (folder == null || folder.isEmpty()) ? 
                           datePath + "/" + secureFileName : 
                           folder + "/" + datePath + "/" + secureFileName;
        
        try (InputStream inputStream = file.getInputStream()) {
            // 上传文件到MinIO
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .stream(inputStream, file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());
            
            // 生成访问URL
            String fileUrl = endpoint + "/" + bucketName + "/" + objectName;
            
            // 返回文件信息
            Map<String, Object> result = new HashMap<>();
            result.put("fileName", secureFileName);
            result.put("originalName", file.getOriginalFilename());
            result.put("size", file.getSize());
            result.put("contentType", file.getContentType());
            result.put("bucketName", bucketName);
            result.put("objectName", objectName);
            result.put("fileKey", objectName);
            result.put("url", fileUrl);
            result.put("uploadTime", LocalDateTime.now());
            
            logger.info("文件上传MinIO成功: {} -> {}/{}", 
                       file.getOriginalFilename(), bucketName, objectName);
            return result;
            
        } catch (Exception e) {
            logger.error("上传文件到MinIO失败", e);
            throw new IOException("文件上传失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean deleteFile(String fileKey) {
        try {
            String bucketName = minioConfig.getBucketName();
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(bucketName)
                    .object(fileKey)
                    .build());
            
            logger.info("MinIO文件删除成功: {}/{}", bucketName, fileKey);
            return true;
        } catch (Exception e) {
            logger.error("删除MinIO文件失败: {}", fileKey, e);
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
        String bucketName = minioConfig.getBucketName();
        return endpoint + "/" + bucketName + "/" + fileKey;
    }
    
    /**
     * 检查文件是否存在
     */
    public boolean fileExists(String fileKey) {
        try {
            String bucketName = minioConfig.getBucketName();
            minioClient.statObject(StatObjectArgs.builder()
                    .bucket(bucketName)
                    .object(fileKey)
                    .build());
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 获取文件元数据
     */
    public Map<String, Object> getFileMetadata(String fileKey) {
        try {
            String bucketName = minioConfig.getBucketName();
            StatObjectResponse stat = minioClient.statObject(StatObjectArgs.builder()
                    .bucket(bucketName)
                    .object(fileKey)
                    .build());
            
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("bucketName", bucketName);
            metadata.put("objectName", fileKey);
            metadata.put("size", stat.size());
            metadata.put("contentType", stat.contentType());
            metadata.put("lastModified", stat.lastModified());
            metadata.put("etag", stat.etag());
            
            return metadata;
        } catch (Exception e) {
            logger.error("获取文件元数据失败: {}", fileKey, e);
            return null;
        }
    }
}