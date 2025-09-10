@echo off
echo ========== 彻底修复Lombok编译问题 ==========

cd /d "%~dp0"

echo 1. 清理所有Maven缓存和编译产物...
if exist "target" rd /s /q "target"
if exist "%USERPROFILE%\.m2\repository\org\projectlombok" rd /s /q "%USERPROFILE%\.m2\repository\org\projectlombok"

echo 2. 清理IDE缓存...
if exist ".idea" rd /s /q ".idea"
if exist "*.iml" del /q "*.iml"

echo 3. 重新下载Lombok依赖...
call mvn dependency:purge-local-repository -DmanualInclude="org.projectlombok:lombok" -q

echo 4. 强制重新编译...
call mvn clean compile -U -X > lombok-fix.log 2>&1

if %ERRORLEVEL% EQU 0 (
    echo ✅ Lombok修复成功！
    echo 尝试启动应用...
    call mvn spring-boot:run
) else (
    echo ❌ Lombok修复失败，查看 lombok-fix.log 获取详细信息
    echo 正在尝试备用修复方案...
    
    echo 5. 尝试降级到Java 17兼容模式...
    call mvn clean compile -Dmaven.compiler.source=17 -Dmaven.compiler.target=17 -U
    
    if %ERRORLEVEL% EQU 0 (
        echo ✅ Java 17兼容模式修复成功！
    ) else (
        echo ❌ 所有修复方案都失败了，请检查 lombok-fix.log
        type lombok-fix.log | findstr "ERROR"
    )
)

pause