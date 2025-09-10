@echo off
echo ========== 检查项目编译和启动状态 ==========
cd /d "%~dp0"

echo.
echo 1. 检查Maven编译...
call mvn clean compile -q
if errorlevel 1 (
    echo ❌ 编译失败
    echo 尝试检查编译错误...
    call mvn compile
    pause
    goto :end
) else (
    echo ✅ 编译成功
)

echo.
echo 2. 启动Spring Boot应用...
start /min cmd /c "mvn spring-boot:run > startup.log 2>&1"

echo 等待应用启动 (10秒)...
for /l %%i in (1,1,10) do (
    echo 启动中... %%i/10
    timeout /t 1 /nobreak >nul
)

echo.
echo 3. 检查应用状态...
echo 尝试访问健康检查端点...

:: 使用PowerShell进行HTTP测试
powershell -Command "try { $response = Invoke-WebRequest -Uri 'http://localhost:8080/api/health' -TimeoutSec 5; Write-Host '✅ 应用运行正常: ' $response.StatusCode } catch { Write-Host '❌ 应用未启动或端口未监听' }"

echo.
echo 4. 检查H2控制台...
powershell -Command "try { $response = Invoke-WebRequest -Uri 'http://localhost:8080/h2-console' -TimeoutSec 5; Write-Host '✅ H2控制台可访问: ' $response.StatusCode } catch { Write-Host '❌ H2控制台不可访问' }"

echo.
echo ========== 检查完成 ==========
echo 如果应用正在运行，可以访问:
echo - 应用健康检查: http://localhost:8080/api/health
echo - 应用状态: http://localhost:8080/api/status
echo - H2数据库控制台: http://localhost:8080/h2-console

:end
pause