@echo off
:: Lombok问题修复脚本
:: 用于VS Code + Spring Boot 3.2 + Java 21环境
:: 解决Lombok注解处理器问题

echo ================================
echo   Lombok问题修复脚本 v2.0
echo ================================

echo.
echo [1/6] 检查Java版本...
java -version 2>&1 | findstr "21.0"
if %errorlevel% neq 0 (
    echo 警告: 请确保使用Java 21
)

echo.
echo [2/6] 检查Lombok版本...
findstr "lombok.version" pom.xml | findstr "1.18.34"
if %errorlevel% neq 0 (
    echo 警告: 请确保Lombok版本为1.18.34
)

echo.
echo [3/6] 清理Maven缓存...
mvn clean -q
if %errorlevel% neq 0 (
    echo 错误: Maven清理失败
    pause
    exit /b 1
)

echo.
echo [4/6] 清理特定依赖缓存...
mvn dependency:purge-local-repository -DmanualInclude="org.projectlombok:lombok-mapstruct-binding" -q

echo.
echo [5/6] 重新编译项目...
mvn compile -q
if %errorlevel% neq 0 (
    echo 错误: 编译失败，请检查配置
    echo.
    echo 常见问题检查:
    echo - 确保lombok.config文件存在
    echo - 确保pom.xml中的注解处理器配置正确
    echo - 确保所有依赖版本一致
    pause
    exit /b 1
)

echo.
echo [6/6] 验证Lombok是否正常工作...
if exist "target\classes\com\globalfashion\entity\User.class" (
    echo ✓ 编译成功，Lombok正常工作
) else (
    echo ✗ 编译可能有问题
)

echo.
echo ================================
echo   修复完成！
echo ================================
echo.
echo 如果问题仍然存在，请检查:
echo 1. VS Code是否安装了Java扩展包
echo 2. 是否重启了VS Code
echo 3. 是否执行了"Java: Reload Projects"
echo.
pause