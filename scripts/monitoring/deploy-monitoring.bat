@echo off
chcp 65001 >nul

REM 监控服务部署和测试脚本
REM Global Fashion Store 监控系统

echo 🚀 启动监控服务...

REM 启动 Prometheus 和 Grafana
echo 📊 启动 Prometheus...
docker-compose up -d prometheus

echo 📈 启动 Grafana...
docker-compose up -d grafana

REM 等待服务启动
echo ⏳ 等待服务启动...
timeout /t 30 /nobreak >nul

REM 检查服务状态
echo 🔍 检查服务状态...
echo Prometheus status:
curl -s http://localhost:9090/-/healthy || echo Prometheus 未就绪

echo Grafana status:  
curl -s http://localhost:3001/api/health || echo Grafana 未就绪

REM 显示访问信息
echo.
echo ✅ 监控服务部署完成！
echo.
echo 📊 Prometheus: http://localhost:9090
echo    - 查看目标: http://localhost:9090/targets
echo    - 查看指标: http://localhost:9090/graph
echo.
echo 📈 Grafana: http://localhost:3001
echo    - 用户名: admin
echo    - 密码: admin123
echo.
echo 🔧 下一步：
echo 1. 启动后端应用程序
echo 2. 在 Grafana 中导入仪表盘
echo 3. 配置告警通知
echo.

REM 检查后端应用状态
echo 🔍 检查后端应用状态...
curl -s http://localhost:8080/actuator/health >nul 2>&1
if %errorlevel% == 0 (
    echo ✅ 后端应用正在运行
    echo 📊 Actuator端点: http://localhost:8080/actuator
    echo 📈 Prometheus指标: http://localhost:8080/actuator/prometheus
) else (
    echo ⚠️  后端应用未启动，请先启动后端应用以获取完整监控数据
    echo 启动命令: cd backend ^&^& mvnw spring-boot:run
)

pause