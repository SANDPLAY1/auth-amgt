package com.example.authamgt.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

public interface FileStorageService {
    
    /**
     * 上传文件
     * @param file 文件
     * @param folder 文件夹路径（可选）
     * @return 文件访问URL和其他元数据
     */
    Map<String, Object> uploadFile(MultipartFile file, String folder) throws IOException;
    
    /**
     * 删除文件
     * @param fileKey 文件唯一标识
     * @return 是否删除成功
     */
    boolean deleteFile(String fileKey);
    
    /**
     * 生成安全的文件名
     * @param originalFilename 原始文件名
     * @return 安全的文件名
     */
    String generateSecureFileName(String originalFilename);
    
    /**
     * 验证文件类型
     * @param file 文件
     * @return 是否允许上传
     */
    boolean validateFileType(MultipartFile file);
    
    /**
     * 获取文件访问URL
     * @param fileKey 文件标识
     * @return 访问URL
     */
    String getFileUrl(String fileKey);
}