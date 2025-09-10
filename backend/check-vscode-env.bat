@echo off
chcp 65001
echo ========================================
echo VS Code + Java + Lombok 环境检查
echo ========================================

echo 📋 正在检查环境配置...
echo.

REM 检查Java版本
echo 1. 检查Java版本:
java -version 2>&1 | findstr /C:"version"
if %ERRORLEVEL% neq 0 (
    echo    ❌ Java未安装或未正确配置PATH
    echo    💡 请安装Java 17+并设置JAVA_HOME和PATH环境变量
) else (
    for /f "tokens=3" %%g in ('java -version 2^>^&1 ^| findstr /C:"version"') do (
        set JAVA_VERSION=%%g
    )
    echo    ✅ Java版本检查通过
)
echo.

REM 检查JAVA_HOME
echo 2. 检查JAVA_HOME环境变量:
if "%JAVA_HOME%"=="" (
    echo    ❌ JAVA_HOME环境变量未设置
    echo    💡 请设置JAVA_HOME指向Java安装目录
) else (
    echo    ✅ JAVA_HOME: %JAVA_HOME%
)
echo.

REM 检查Maven
echo 3. 检查Maven:
mvn -version >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo    ❌ Maven未安装或未正确配置PATH
    echo    💡 请安装Maven并设置PATH环境变量
) else (
    echo    ✅ Maven版本检查通过
    mvn -version | findstr "Apache Maven"
)
echo.

REM 检查VS Code
echo 4. 检查VS Code:
code --version >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo    ❌ VS Code未安装或未正确配置PATH
    echo    💡 请安装VS Code并确保添加到PATH环境变量
) else (
    echo    ✅ VS Code版本检查通过
    code --version | findstr /V "commit"
)
echo.

REM 检查项目文件
echo 5. 检查项目文件结构:
cd /d "%~dp0"
if exist "pom.xml" (
    echo    ✅ 找到pom.xml文件
) else (
    echo    ❌ 未找到pom.xml文件
    echo    💡 请确保在正确的项目目录执行此脚本
)

if exist ".vscode\settings.json" (
    echo    ✅ 找到VS Code配置文件
) else (
    echo    ❌ 未找到VS Code配置文件
    echo    💡 VS Code配置文件可能需要重新创建
)

if exist "lombok.config" (
    echo    ✅ 找到Lombok配置文件
) else (
    echo    ❌ 未找到Lombok配置文件
    echo    💡 Lombok配置文件可能需要重新创建
)
echo.

REM 检查Maven项目
echo 6. 检查Maven项目依赖:
call mvn dependency:tree -Dincludes=org.projectlombok:lombok >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo    ⚠️  Maven依赖检查失败，可能需要重新下载依赖
) else (
    echo    ✅ Lombok依赖配置正确
)
echo.

echo ========================================
echo 📋 检查完成！
echo.
echo 🚀 接下来的步骤：
echo 1. 打开VS Code：在项目根目录运行 'code .'
echo 2. 安装推荐扩展：VS Code会提示安装推荐的扩展
echo 3. 等待Java语言服务器启动完成（查看状态栏）
echo 4. 如有问题，运行 fix-lombok-vscode.bat
echo.
echo 📖 详细文档：
echo - VSCODE_LOMBOK_SETUP.md (VS Code专用指南)
echo - LOMBOK_SOLUTION_GUIDE.md (完整解决方案)
echo ========================================
pause