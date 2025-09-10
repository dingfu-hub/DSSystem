@echo off
chcp 65001
echo ========================================
echo VS Code Lombok 即时修复脚本
echo ========================================

echo 🔧 第1步：强制Maven重新编译...
cd /d "%~dp0"
call mvn clean compile -DskipTests=true
if %ERRORLEVEL% neq 0 (
    echo ❌ 编译失败！
    pause
    exit /b 1
)

echo 🧹 第2步：清理VS Code Java缓存...
if exist "%USERPROFILE%\.vscode\extensions" (
    echo 正在清理VS Code Java语言服务器缓存...
    for /d %%i in ("%USERPROFILE%\.vscode\extensions\redhat.java-*") do (
        if exist "%%i\server\config_win\org.eclipse.osgi" (
            echo 删除: %%i\server\config_win\org.eclipse.osgi
            rmdir /s /q "%%i\server\config_win\org.eclipse.osgi" 2>nul
        )
    )
)

echo 🔄 第3步：重新生成项目文件...
call mvn dependency:resolve
call mvn eclipse:eclipse

echo 📋 第4步：检查Lombok依赖...
call mvn dependency:tree -Dincludes=org.projectlombok:lombok

echo ========================================
echo ✅ 修复完成！
echo.
echo 🚀 现在请执行以下步骤：
echo.
echo 1. 如果VS Code已打开，请按 Ctrl+Shift+P
echo 2. 输入: Developer: Reload Window
echo 3. 等待重新加载完成后，按 Ctrl+Shift+P
echo 4. 输入: Java: Clean Workspace
echo 5. 选择 "Restart and delete" 选项
echo 6. 等待Java语言服务器重新启动
echo.
echo 如果仍有问题，请重新打开VS Code：
echo code .
echo ========================================
pause
