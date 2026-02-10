# MinIO 使用指南

## 启动MinIO服务

### Docker方式（推荐）
```bash
docker run -p 9000:9000 -p 9001:9001 \
  --name minio \
  -v /tmp/minio/data:/data \
  -e "MINIO_ROOT_USER=minioadmin" \
  -e "MINIO_ROOT_PASSWORD=minioadmin" \
  quay.io/minio/minio server /data --console-address ":9001"
```

### 直接下载运行
1. 从官网下载对应系统的MinIO服务器
2. 运行命令：
```bash
# Linux/macOS
./minio server /tmp/minio-data --console-address ":9001"

# Windows
minio.exe server D:\minio-data --console-address ":9001"
```

## 访问MinIO管理界面
- 控制台地址：http://localhost:9001
- 默认账号密码：minioadmin/minioadmin

## 配置说明

### 修改存储类型
在 `src/main/resources/application.properties` 中：
```properties
# 使用本地存储
file.storage.type=local

# 使用MinIO存储
file.storage.type=minio
```

### MinIO连接配置
```properties
minio.endpoint=http://localhost:9000      # MinIO服务地址
minio.access-key=minioadmin               # 访问密钥
minio.secret-key=minioadmin               # 秘密密钥
minio.bucket-name=auth-amgt-files         # 存储桶名称
```

## 文件存储路径对比

### 本地存储 (storage.type=local)
```
本地文件系统
└── /tmps/
    └── 2024/
        └── 01/
            └── 01/
                ├── a1b2c3d4_1704067200000_filename.jpg
                └── e5f6g7h8_1704067260000_document.pdf
```

### MinIO存储 (storage.type=minio)
```
MinIO对象存储
└── auth-amgt-files (bucket)
    └── 2024/
        └── 01/
            └── 01/
                ├── a1b2c3d4_1704067200000_filename.jpg
                └── e5f6g7h8_1704067260000_document.pdf
```

## 切换存储类型的步骤

1. **修改配置文件**
   ```properties
   file.storage.type=minio  # 或 local
   ```

2. **重启应用**
   ```bash
   mvn clean package
   # 部署到Tomcat并重启
   ```

3. **验证功能**
   - 访问上传页面：http://localhost:8080/auth-amgt
   - 上传文件测试
   - 检查文件存储位置

## 安全建议

1. **生产环境修改默认密码**
2. **启用HTTPS**
3. **配置防火墙规则**
4. **定期备份数据**
5. **监控存储使用情况**

## 故障排除

### 常见问题
1. **连接拒绝**：检查MinIO服务是否启动
2. **权限错误**：确认access-key和secret-key正确
3. **存储桶不存在**：服务启动时会自动创建
4. **文件无法访问**：检查bucket策略设置

### 日志查看
```bash
# 查看应用日志
tail -f logs/catalina.out

# 查看MinIO日志
docker logs minio
```