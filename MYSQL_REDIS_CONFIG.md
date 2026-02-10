# MySQL和Redis配置说明

## 配置概览

本项目已集成MySQL数据库和Redis缓存，配置如下：

## MySQL配置

### 1. 数据库连接参数
```properties
# application.properties
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.url=jdbc:mysql://localhost:3306/auth_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false
spring.datasource.username=root
spring.datasource.password=123456
```

### 2. Druid连接池配置
```properties
spring.datasource.druid.initial-size=5
spring.datasource.druid.min-idle=5
spring.datasource.druid.max-active=20
spring.datasource.druid.max-wait=60000
```

### 3. 使用示例
```java
@Autowired
private JdbcTemplate jdbcTemplate;

// 查询示例
String sql = "SELECT * FROM users WHERE username = ?";
List<Map<String, Object>> users = jdbcTemplate.queryForList(sql, username);

// 插入示例
String insertSql = "INSERT INTO users (username, email) VALUES (?, ?)";
jdbcTemplate.update(insertSql, username, email);
```

## Redis配置

### 1. Redis服务器配置
```properties
# application.properties
spring.redis.host=localhost
spring.redis.port=6379
spring.redis.password=
spring.redis.database=0
```

### 2. 连接池配置
```properties
spring.redis.lettuce.pool.max-active=20
spring.redis.lettuce.pool.max-idle=10
spring.redis.lettuce.pool.min-idle=0
spring.redis.timeout=2000
```

### 3. 使用示例
```java
@Autowired
private StringRedisTemplate stringRedisTemplate;

// 设置缓存
stringRedisTemplate.opsForValue().set("key", "value", 30, TimeUnit.MINUTES);

// 获取缓存
String value = stringRedisTemplate.opsForValue().get("key");

// 删除缓存
stringRedisTemplate.delete("key");
```

## 测试接口

项目提供了以下测试接口来验证配置是否正确：

### 1. 测试数据库连接
```
GET /api/test/db
```

### 2. 测试Redis连接
```
GET /api/test/redis
```

### 3. 测试用户查询（带缓存）
```
GET /api/test/user/{username}
```

## 数据库表结构示例

```sql
CREATE DATABASE IF NOT EXISTS auth_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE auth_db;

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

## 启动前准备

1. **安装MySQL**
   - 确保MySQL服务正在运行
   - 创建数据库：`auth_db`
   - 创建用户表（参考上面的SQL）

2. **安装Redis**
   - 确保Redis服务正在运行
   - 默认端口：6379

3. **修改配置**
   - 根据实际环境修改`application.properties`中的数据库和Redis连接参数

## 常见问题

### 1. 数据库连接失败
- 检查MySQL服务是否启动
- 确认数据库地址、端口、用户名、密码是否正确
- 检查防火墙设置

### 2. Redis连接失败
- 检查Redis服务是否启动
- 确认Redis地址和端口是否正确
- 检查是否有密码保护

### 3. 连接池配置优化
根据实际并发需求调整连接池参数：
- `initial-size`: 初始连接数
- `max-active`: 最大连接数
- `max-wait`: 获取连接最大等待时间

## 性能优化建议

1. **数据库方面**
   - 合理设计索引
   - 使用连接池
   - 定期优化慢查询

2. **Redis方面**
   - 合理设置过期时间
   - 使用合适的序列化方式
   - 监控内存使用情况

3. **缓存策略**
   - 热点数据优先缓存
   - 设置合理的过期时间
   - 及时清理无效缓存