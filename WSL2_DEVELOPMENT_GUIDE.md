# WSL2 开发环境配置指南

## 问题说明

WSL2 目前不完全支持 Unix 域套接字（Unix Domain Sockets），这导致 `runIde` 任务无法启动沙盒 IDE。错误信息：
```
java.net.SocketException: Operation not supported
```

## 推荐方案：使用 Windows IntelliJ IDEA

### 步骤 1: 在 Windows 上安装 IntelliJ IDEA

1. 下载并安装 [IntelliJ IDEA Community Edition](https://www.jetbrains.com/idea/download/)
2. 确保版本 >= 2023.3（与项目配置的 platformVersion 匹配）

### 步骤 2: 在 Windows IDEA 中打开 WSL 项目

1. 打开 IntelliJ IDEA
2. 选择 **File → Open**
3. 导航到 `\\wsl$\Ubuntu\mnt\d\LenovoDRJ_Kotlin`（或你的 WSL 发行版对应的路径）
   - 也可以在文件资源管理器地址栏输入 `\\wsl$` 浏览 WSL 文件系统
4. 点击 **OK** 打开项目

### 步骤 3: 配置项目 SDK

1. 打开 **File → Project Structure** (Ctrl+Alt+Shift+S)
2. **Project → SDK**: 选择或添加 JDK 21
   - 如果没有 JDK 21，点击 **Add SDK → Download JDK**，选择版本 21
3. **Project → Language level**: 选择 21
4. 点击 **Apply**

### 步骤 4: 配置 Gradle

1. 打开 **Settings** (Ctrl+Alt+S)
2. 导航到 **Build, Execution, Deployment → Build Tools → Gradle**
3. **Gradle JVM**: 选择 **Project SDK**
4. 点击 **Apply → OK**

### 步骤 5: 同步项目

1. 点击右侧 Gradle 工具窗口的刷新按钮 🔄
2. 等待 Gradle 同步完成（首次可能需要 5-10 分钟下载依赖）

### 步骤 6: 运行沙盒 IDE

1. 打开 **Run/Debug Configurations** 下拉菜单
2. 选择 **Run Plugin** 或点击绿色运行按钮
3. 这将启动带有你插件的沙盒 IntelliJ IDEA 实例

### 步骤 7: 验证插件功能

1. 在沙盒 IDE 中，打开测试场景文件夹：`test-scenarios/`
2. 检查代码中的违规是否被正确高亮：
   - `SecurityViolations.kt` - 安全问题
   - `MaintainabilityViolations.kt` - 可维护性问题
   - `ReliabilityAndNaming.kt` - 可靠性和命名规范问题

## 替代方案：本地 Linux 环境

如果你有纯 Linux 环境（非 WSL），可以直接在该环境中运行：

```bash
./gradlew runIde
```

## 构建插件分发包

无论使用哪种开发方式，都可以构建插件：

```bash
./gradlew buildPlugin
```

构建产物位于：`build/distributions/lenovo-drj-kotlin-1.0.0.zip`

## 安装插件到 IntelliJ IDEA

### 方法一：从磁盘安装
1. 打开 IntelliJ IDEA
2. **File → Settings → Plugins → ⚙️ → Install Plugin from Disk...**
3. 选择 `build/distributions/lenovo-drj-kotlin-1.0.0.zip`
4. 重启 IDE

### 方法二：Marketplace（发布后用）
1. **File → Settings → Plugins → Marketplace**
2. 搜索 "Lenovo DRJ Kotlin Analyzer"
3. 点击 Install

## 常见问题

### Q: 可以不启动沙盒 IDE 直接测试吗？
A: 可以。构建插件后直接在主 IDE 中安装，然后用主 IDE 打开测试项目查看效果。

### Q: WSL2 将来会支持沙盒 IDE 吗？
A: WSL2 对 Unix 域套接字的支持正在改进中。可以定期检查 Windows 更新和 WSL 版本。

### Q: 能否在 WSL2 中使用远程开发？
A: 可以配置 JetBrains Gateway + SSH 到 WSL2，但这对于插件开发可能过于复杂。

## 参考

- [IntelliJ Platform Plugin Development](https://plugins.jetbrains.com/docs/intellij/developing-plugins.html)
- [WSL2 Unix Socket Support](https://github.com/microsoft/WSL/issues/4240)
