# Lombok IDE配置说明

## 如果使用IntelliJ IDEA:
1. 安装Lombok插件：File -> Settings -> Plugins -> 搜索"Lombok" -> 安装
2. 启用注解处理：File -> Settings -> Build, Execution, Deployment -> Compiler -> Annotation Processors -> 勾选"Enable annotation processing"
3. 确保项目使用正确的Java版本（Java 17+）

## 如果使用Eclipse:
1. 下载lombok.jar文件：https://projectlombok.org/download
2. 运行：java -jar lombok.jar
3. 选择Eclipse安装目录并安装
4. 重启Eclipse

## 如果使用Visual Studio Code:
1. 安装扩展：Extension Pack for Java
2. 安装扩展：Language Support for Java by Red Hat
3. 在settings.json中添加：
   "java.compile.nullAnalysis.mode": "automatic"
   "java.configuration.updateBuildConfiguration": "automatic"

## 如果使用NetBeans:
1. NetBeans 12+ 内置Lombok支持
2. 确保项目的Java版本设置为17+
3. 如果仍有问题，在项目属性中的"Libraries"添加Lombok JAR

## 通用解决方案：
1. 清理并重新构建项目：mvn clean compile
2. 刷新IDE项目缓存
3. 确保所有相关的注解处理器都正确配置
4. 检查JAVA_HOME环境变量指向Java 17+

## 故障排除：
如果仍然遇到Lombok相关错误：
1. 检查Lombok版本是否与Java版本兼容
2. 确保IDE插件版本是最新的
3. 尝试删除.m2/repository中的Lombok缓存
4. 重新导入Maven项目