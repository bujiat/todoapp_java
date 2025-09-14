@echo off
echo ========================================
echo    Todo Application Backend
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
echo 编译项目...
mvn clean compile
if %errorlevel% neq 0 (
    echo 错误: 项目编译失败
    pause
    exit /b 1
)

echo.
echo 运行测试...
mvn test
if %errorlevel% neq 0 (
    echo 警告: 测试失败，但继续启动应用
)

echo.
echo 启动应用...
echo 应用将在 http://localhost:8000 启动
echo API文档地址: http://localhost:8000/swagger-ui.html
echo.
mvn spring-boot:run

pause
