@echo off
echo 正在编译和打包认证管理系统...

mvn clean package

if %ERRORLEVEL% EQU 0 (
    echo.
    echo 构建成功！WAR文件位置：target/auth-amgt.war
    echo.
    echo 部署说明：
    echo 1. 将 target/auth-amgt.war 复制到Tomcat的webapps目录
    echo 2. 启动Tomcat服务器
    echo 3. 访问 http://localhost:8080/auth-amgt
) else (
    echo 构建失败，请检查错误信息
)

pause