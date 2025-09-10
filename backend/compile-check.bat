@echo off
cd /d "C:\Users\付立定\Desktop\电商系统\backend"
echo Compiling project...
mvn clean compile -DskipTests -q
if %ERRORLEVEL% EQU 0 (
    echo Compilation successful!
) else (
    echo Compilation failed!
    exit /b 1
)