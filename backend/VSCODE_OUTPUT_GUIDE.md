# VS Code Java 输出面板查看指南

## 🖼️ 步骤图解

### 步骤1: 打开输出面板
```
VS Code界面:
┌─────────────────────────────────────────┐
│ 文件  编辑  选择  查看  转到  运行  终端  │ ← 菜单栏
├─────────────────────────────────────────┤
│                                         │
│          代码编辑区域                    │
│                                         │
├─────────────────────────────────────────┤
│ 输出  问题  终端  调试控制台             │ ← 底部面板
└─────────────────────────────────────────┘
```

**操作**: 点击底部的 "输出" 标签

### 步骤2: 选择Java语言支持
```
输出面板:
┌─────────────────────────────────────────┐
│ 输出 ▼ [下拉菜单]                  清除 │
├─────────────────────────────────────────┤
│ 下拉菜单选项:                           │
│ ✓ Language Support for Java(TM)        │ ← 选择这个
│   Extension Host                        │
│   Tasks                                 │
│   Git                                   │
│   Terminal                              │
└─────────────────────────────────────────┘
```

### 步骤3: 查看Java日志
```
Java输出内容示例:
┌─────────────────────────────────────────┐
│ [Info] Java Language Server started     │
│ [Warn] Cannot resolve lombok methods    │ ← 这类信息很重要
│ [Error] Missing annotation processor    │ ← Lombok相关错误
│ [Info] Building workspace...           │
└─────────────────────────────────────────┘
```

## 🔍 常见的Lombok相关日志信息

### ✅ 正常工作的日志:
```
[Info] Annotation processors: [lombok, mapstruct]
[Info] Lombok agent loaded successfully
[Info] Building workspace... 100%
```

### ❌ 有问题的日志:
```
[Error] Cannot find symbol: method getUsername()
[Warn] Lombok annotation processor not found
[Error] Missing javaagent for lombok
```

## 🚀 快速检查清单

1. **打开输出面板**: Ctrl+Shift+U 或 菜单→查看→输出
2. **选择Java支持**: 下拉菜单选择 "Language Support for Java"
3. **查找Lombok**: 搜索日志中的 "lombok" 关键词
4. **检查错误**: 看是否有红色的 [Error] 信息
5. **检查警告**: 看是否有黄色的 [Warn] 信息

## 📝 如果看到Lombok错误

常见错误和解决方案:

### 错误1: "Cannot find symbol: method getUsername()"
**原因**: Lombok没有生成getter方法
**解决**: 执行 Java: Clean Workspace

### 错误2: "Lombok annotation processor not found"
**原因**: javaagent配置不正确
**解决**: 检查 .vscode/settings.json 配置

### 错误3: "Missing javaagent for lombok"
**原因**: VS Code没有加载Lombok agent
**解决**: 重启VS Code并清理工作空间

## 💡 小贴士

- 日志会实时更新，可以边操作边观察
- 如果日志太多，可以点击"清除"按钮清空
- 重要的错误信息通常在最新的几行中
- 可以复制日志内容发送给技术支持