@echo off
cd /d "%~dp0"
echo ========== 测试编译状态 ==========

echo 1. 清理目标目录...
call mvn clean > compile-test.log 2>&1

echo 2. 编译项目...
call mvn compile >> compile-test.log 2>&1

if %ERRORLEVEL% EQU 0 (
    echo ✅ 编译成功！
    echo 尝试启动Spring Boot应用...
    
    echo 3. 启动应用测试...
    timeout /t 2 /nobreak >nul
    start /min cmd /c "mvn spring-boot:run > app-startup.log 2>&1"
    
    echo 等待应用启动...
    timeout /t 15 /nobreak >nul
    
    echo 4. 测试健康检查端点...
    powershell -Command "try { $response = Invoke-WebRequest -Uri 'http://localhost:8081/api/health' -TimeoutSec 5; Write-Host '✅ 应用启动成功: ' $response.Content } catch { Write-Host '❌ 应用启动失败或端口不可访问: ' $_.Exception.Message }"
) else (
    echo ❌ 编译失败！
    echo 详细错误信息：
    type compile-test.log | findstr "ERROR"
)

echo.
echo ========== 测试完成 ==========
pause