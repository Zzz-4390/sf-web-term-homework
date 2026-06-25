@echo off
chcp 65001 >nul
echo ============================================
echo   校园失物招领管理系统 - 后端启动脚本
echo ============================================
echo.

:: 设置 JAVA_HOME 为系统 JDK 路径（根据实际情况修改）
set JAVA_HOME=C:\Program Files\Java\jdk-21
set PATH=%JAVA_HOME%\bin;%PATH%

echo [1/2] 检查 Java 环境...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到 Java，请安装 JDK 21 或修改本脚本中的 JAVA_HOME 路径
    pause
    exit /b 1
)
echo          Java 版本:
java -version

echo.
echo [2/2] 启动后端服务 (端口 8080)...
echo.
mvn spring-boot:run

pause
