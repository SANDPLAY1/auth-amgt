# Authentication and Management System

这是一个基于传统Spring框架和Tomcat的传统Web应用，使用Java 8开发。

## 技术栈

- Spring Framework 5.3.27
- Java 8
- Tomcat (外部部署)
- Maven
- JSP/JSTL

## 项目结构

- `web.xml` - Web应用配置文件
- `spring-mvc.xml` - Spring MVC配置
- `HomeController.java` - 控制器示例
- `home.jsp` - 主页视图

## 部署方式

### 1. 编译打包
```bash
mvn clean package
```
或使用提供的脚本：
```bash
build.bat
```

### 2. 部署到Tomcat
1. 将生成的 `target/auth-amgt.war` 文件复制到Tomcat的 `webapps` 目录
2. 启动Tomcat服务器
3. 访问应用

## 访问地址

- 主页: http://localhost:8080/auth-amgt
- 健康检查: http://localhost:8080/auth-amgt/health
- API信息: http://localhost:8080/auth-amgt/api/info

## 配置说明

- 使用传统Spring MVC架构
- 支持JSP页面渲染
- 包含JSON API接口
- UTF-8字符编码支持