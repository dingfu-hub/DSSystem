# VS Code 中使用 Lombok 配置指南

## 🚀 快速配置步骤

### 1. 安装必需的扩展

在VS Code中安装以下扩展：

1. **Extension Pack for Java** (必须)
   - 包含了Language Support for Java(TM) by Red Hat
   - 包含了Debugger for Java
   - 包含了Test Runner for Java
   - 包含了Maven for Java
   - 包含了Project Manager for Java
   - 包含了Visual Studio IntelliCode

2. **Language Support for Java(TM) by Red Hat** (必须)
   - 提供Java语言支持
   - 自动支持Lombok（无需额外插件）

### 2. VS Code 设置配置

在项目根目录创建或编辑 `.vscode/settings.json`：

```json
{
    // Java配置
    "java.configuration.updateBuildConfiguration": "automatic",
    "java.compile.nullAnalysis.mode": "automatic",
    "java.saveActions.organizeImports": true,
    
    // Lombok支持
    "java.jdt.ls.vmargs": "-XX:+UseParallelGC -XX:GCTimeRatio=4 -XX:AdaptiveSizePolicyWeight=90 -Dsun.zip.disableMemoryMapping=true -Xmx2G -Xms100m",
    
    // Maven配置
    "java.configuration.maven.userSettings": null,
    "maven.terminal.useJavaHome": true,
    
    // 代码格式化
    "java.format.settings.url": "https://raw.githubusercontent.com/google/styleguide/gh-pages/eclipse-java-google-style.xml",
    "java.format.settings.profile": "GoogleStyle",
    
    // 自动保存和格式化
    "editor.formatOnSave": true,
    "editor.codeActionsOnSave": {
        "source.organizeImports": true
    },
    
    // 文件关联
    "files.associations": {
        "*.java": "java"
    }
}
```

### 3. 项目级别的VS Code配置

创建 `.vscode/launch.json` 用于调试配置：

```json
{
    "version": "0.2.0",
    "configurations": [
        {
            "type": "java",
            "name": "Launch GlobalFashion Store",
            "request": "launch",
            "mainClass": "com.globalfashion.TempApplication",
            "projectName": "global-fashion-store",
            "args": "",
            "vmArgs": "-Dspring.profiles.active=dev",
            "env": {
                "JAVA_HOME": "${env:JAVA_HOME}"
            }
        }
    ]
}
```

创建 `.vscode/tasks.json` 用于构建任务：

```json
{
    "version": "2.0.0",
    "tasks": [
        {
            "label": "maven: clean compile",
            "type": "shell",
            "command": "mvn",
            "args": ["clean", "compile"],
            "group": {
                "kind": "build",
                "isDefault": true
            },
            "options": {
                "cwd": "${workspaceFolder}/backend"
            },
            "presentation": {
                "echo": true,
                "reveal": "always",
                "focus": false,
                "panel": "shared"
            },
            "problemMatcher": ["$maven"]
        },
        {
            "label": "maven: spring-boot:run",
            "type": "shell",
            "command": "mvn",
            "args": ["spring-boot:run"],
            "group": "build",
            "options": {
                "cwd": "${workspaceFolder}/backend"
            },
            "presentation": {
                "echo": true,
                "reveal": "always",
                "focus": false,
                "panel": "shared"
            },
            "isBackground": true
        },
        {
            "label": "fix lombok issues",
            "type": "shell",
            "command": "${workspaceFolder}/backend/fix-lombok.bat",
            "group": "build",
            "presentation": {
                "echo": true,
                "reveal": "always",
                "focus": false,
                "panel": "shared"
            }
        }
    ]
}
```

## 🔧 故障排除

### 常见问题及解决方案

#### 1. Lombok注解不生效
**症状**: 代码中使用了@Data等注解，但是无法找到getter/setter方法

**解决方案**:
1. 确保安装了正确的Java扩展
2. 重新加载窗口：`Ctrl+Shift+P` → "Developer: Reload Window"
3. 清理Java工作空间：`Ctrl+Shift+P` → "Java: Clean Workspace"

#### 2. 编译错误：找不到Lombok生成的方法
**症状**: 在其他类中调用Lombok生成的方法时报错

**解决方案**:
1. 检查Java版本：确保使用Java 17+
2. 运行Maven编译：`Ctrl+Shift+P` → "Tasks: Run Task" → "maven: clean compile"
3. 重启VS Code

#### 3. 自动完成不工作
**症状**: 无法自动完成Lombok生成的方法

**解决方案**:
1. 等待Java语言服务器完全启动（查看状态栏）
2. 强制刷新：`Ctrl+Shift+P` → "Java: Refresh Projects"

## 📱 VS Code中的实用快捷键

```
Ctrl+Shift+P        打开命令面板
Ctrl+Shift+O        快速导航到符号
Ctrl+.              快速修复/重构
F2                  重命名符号
Shift+F12           查找所有引用
Ctrl+F12            转到实现
Ctrl+Shift+F        全局搜索
F5                  启动调试
Ctrl+F5             启动不调试
```

## 🛠️ VS Code中的Maven操作

### 使用命令面板操作Maven
1. `Ctrl+Shift+P` 打开命令面板
2. 输入 "Java" 查看所有Java相关命令
3. 常用命令：
   - "Java: Refresh Projects" - 刷新项目
   - "Java: Clean Workspace" - 清理工作空间
   - "Java: Rebuild Projects" - 重建项目

### 使用任务运行Maven
1. `Ctrl+Shift+P` → "Tasks: Run Task"
2. 选择预定义的Maven任务：
   - "maven: clean compile" - 清理并编译
   - "maven: spring-boot:run" - 启动Spring Boot应用
   - "fix lombok issues" - 修复Lombok问题

## 🔍 调试技巧

### 1. 设置断点
- 在代码行号左侧点击设置断点
- 红色圆点表示断点已设置

### 2. 启动调试
- 按 `F5` 启动调试
- 或使用 `Ctrl+Shift+D` 打开调试视图

### 3. 调试控制
```
F5      继续执行
F10     单步跳过
F11     单步进入
Shift+F11  单步跳出
Ctrl+Shift+F5  重启调试
```

## 📋 检查清单

在VS Code中使用Lombok前，确保：

- [ ] 已安装Extension Pack for Java
- [ ] Java版本为17或更高
- [ ] 已配置正确的JAVA_HOME环境变量
- [ ] .vscode/settings.json 配置正确
- [ ] Maven项目已正确导入
- [ ] 等待Java语言服务器完全启动

## 🆘 如果仍有问题

1. **重启VS Code**
2. **运行修复脚本**: 在终端中执行 `backend/fix-lombok.bat`
3. **查看Java扩展日志**:
   - `Ctrl+Shift+P` → "Developer: Show Logs"
   - 选择 "Extension Host"
4. **检查输出面板**:
   - `Ctrl+Shift+U` 查看输出
   - 选择 "Language Support for Java"

## 📞 获取帮助

如果问题持续存在：
- 查看项目的 `LOMBOK_SOLUTION_GUIDE.md` 文件
- 运行 `backend/fix-lombok.bat` 自动修复脚本
- 检查控制台输出中的错误信息

---

**提示**: VS Code的Java支持非常强大，大多数Lombok问题都可以通过正确的配置和扩展安装来解决。确保始终使用最新版本的扩展以获得最佳体验。