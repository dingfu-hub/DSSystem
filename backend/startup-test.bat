@echo off
echo 开始测试Spring Boot启动...
cd /d "%~dp0"

echo 检查Java版本:
java -version

echo 开始Maven编译...
call mvn clean compile -q

if %ERRORLEVEL% NEQ 0 (
    echo Maven编译失败！
    pause
    exit /b 1
)

echo 编译成功，开始启动应用...
echo 应用端口: 8081 (dev profile)
echo H2控制台: http://localhost:8081/h2-console

call mvn spring-boot:run -Dspring-boot.run.profiles=dev

pause