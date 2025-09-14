@echo off
echo ========================================
echo    Todo Application Backend (修复版)
echo ========================================
echo.

echo 检查Java环境...
java -version
if %errorlevel% neq 0 (
    echo 错误: 未找到Java环境，请确保已安装Java 17+
    pause
    exit /b 1
)

echo.
echo 检查Maven环境...
mvn -version
if %errorlevel% neq 0 (
    echo 错误: 未找到Maven环境，请确保已安装Maven 3.6+
    pause
    exit /b 1
)

echo.
echo 清理Maven缓存...
mvn dependency:purge-local-repository -DmanualInclude="org.springframework.boot:spring-boot-starter-parent"

echo.
echo 使用国内镜像源编译项目...
mvn clean compile -s settings.xml
if %errorlevel% neq 0 (
    echo 错误: 项目编译失败，尝试使用离线模式...
    mvn clean compile -o
    if %errorlevel% neq 0 (
        echo 错误: 项目编译失败，请检查网络连接或使用VPN
        pause
        exit /b 1
    )
)

echo.
echo 运行测试...
mvn test -s settings.xml
if %errorlevel% neq 0 (
    echo 警告: 测试失败，但继续启动应用
)

echo.
echo 启动应用...
echo 应用将在 http://localhost:8000 启动
echo API文档地址: http://localhost:8000/swagger-ui.html
echo.
mvn spring-boot:run -s settings.xml

pause
