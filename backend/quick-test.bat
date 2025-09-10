@echo off
cd /d %~dp0
echo ========== 编译测试 ==========
call mvn clean compile -q
if %ERRORLEVEL% NEQ 0 (
    echo 编译失败！
    pause
    exit /b 1
)
echo 编译成功！

echo ========== 启动测试 ==========
echo 启动Spring Boot应用...
timeout /t 2 /nobreak >nul
call mvn spring-boot:run -q &
echo 应用正在启动中...
timeout /t 10 /nobreak >nul

echo ========== 测试API连接 ==========
curl -s http://localhost:8080/actuator/health > nul 2>&1
if %ERRORLEVEL% EQU 0 (
    echo API服务正常运行！
) else (
    echo API服务未响应，可能还在启动中...
)

pause