# DRJ Kotlin Analyzer 部署和测试指南

> 本指南介绍如何在 IntelliJ IDEA 和 Android Studio 中测试和部署该插件

---

## 📋 目录

1. [开发环境准备](#开发环境准备)
2. [本地测试运行](#本地测试运行)
3. [打包插件](#打包插件)
4. [安装到 IDE](#安装到-ide)
5. [验证测试场景](#验证测试场景)
6. [发布到 JetBrains 市场](#发布到-jetbrains-市场)

---

## 开发环境准备

### 必需工具

- **JDK 17+** (必须与 build.gradle.kts 中的 jvmToolchain 一致)
- **Gradle 8.5+**
- **IntelliJ IDEA 2023.3+** 或 **Android Studio Iguana+**
- **Kotlin 1.9.22+**

### 环境检查

```bash
# 检查 JDK 版本
java -version
# 应显示 17 或更高版本

# 检查 Gradle 版本
./gradlew --version
```

### 项目依赖下载

首次运行前，下载所有依赖：

```bash
./gradlew build --refresh-dependencies
```

---

## 本地测试运行

### 方式 1: 使用 runIde 任务（推荐）

此方式会在一个干净的沙盒 IDE 实例中运行插件，非常适合开发调试：

```bash
# 运行社区版 IntelliJ IDEA 沙盒
./gradlew runIde

# 指定不同 IDE 版本（可选）
./gradlew runIde -PplatformVersion=2023.3
```

运行后：
1. 会自动下载并启动一个干净的 IntelliJ IDEA Community Edition
2. 插件已自动安装
3. 你可以打开 `test-scenarios/` 目录测试插件功能
4. 关闭沙盒 IDE 后，修改代码并重新运行 `./gradlew runIde` 即可看到更新

### 方式 2: 使用 runIdeForUiTests

用于 UI 自动化测试：

```bash
./gradlew runIdeForUiTests
```

### 常见问题

**问题 1**: 启动时出现 "Could not find target IDE"
```
解决方案: 等待 Gradle 下载 IDE 分发包，这可能需要几分钟
```

**问题 2**: 端口冲突
```
解决方案: 默认使用 8080 端口，可修改 gradle.properties:
systemProp.idea.auto.reload.enabled=true
```

---

## 打包插件

### 构建分发包

```bash
# 构建插件分发包
./gradlew buildPlugin
```

构建成功后，插件文件位于：
```
build/distributions/lenovo-drj-kotlin-analyzer-<version>.zip
```

### 构建内容

构建结果包含：
- `build/libs/` - 编译后的 class 文件和 JAR
- `build/distributions/` - 可分发的 ZIP 文件
- `build/pluginVerifier/` - 插件兼容性验证报告

### 验证插件

```bash
# 验证插件兼容性
./gradlew verifyPlugin

# 验证特定 IDE 版本
./gradlew verifyPlugin -PverifyPluginIdeVersion=2023.3
```

---

## 安装到 IDE

### 方法 1: 从磁盘安装（推荐用于测试）

1. **打开 IntelliJ IDEA / Android Studio**

2. **进入插件设置**:
   - Windows/Linux: `File → Settings → Plugins`
   - macOS: `IntelliJ IDEA → Preferences → Plugins`

3. **点击设置图标**（齿轮图标）→ **Install Plugin from Disk...**

4. **选择 ZIP 文件**:
   - 导航到 `build/distributions/`
   - 选择 `lenovo-drj-kotlin-analyzer-<version>.zip`
   - 点击 **OK**

5. **重启 IDE**

6. **验证安装**:
   - 打开 `Settings → Editor → Inspections`
   - 展开 `Kotlin` 分组
   - 应看到 `Security`、`Naming`、`Localization` 等 DRJ 规则组

### 方法 2: 通过 Gradle 自动安装

```bash
# 构建并自动安装到本地 IDE
./gradlew installPlugin

# 注意：这会覆盖当前 IDE 中的插件版本
```

### 方法 3: 开发时动态加载

使用 `./gradlew runIde` 会自动加载最新代码，无需手动安装。

---

## 验证测试场景

### 准备测试项目

1. **复制测试场景文件**:
   ```bash
   mkdir -p ~/drj-test-project/src/main/kotlin
   cp test-scenarios/*.kt ~/drj-test-project/src/main/kotlin/
   ```

2. **创建为 Kotlin 项目**:
   - 在 IDE 中打开 `~/drj-test-project`
   - 标记为 Kotlin 项目
   - 等待索引完成

### 测试步骤

#### 1. 验证安全规则 (Security)

打开 `SecurityViolations.kt`，应看到以下高亮：

| 行号 | 代码 | 应触发的规则 | 预期严重程度 |
|-----|------|------------|------------|
| 18 | `val password = "..."` | KT-SEC001 (Hardcoded Secrets) | Warning/Error |
| 30 | `File(userInput)` | KT-SEC002 (Path Traversal) | Warning |
| 50 | `"SELECT * FROM users WHERE name = '$userName'"` | KT-SEC003 (SQL Injection) | Error |
| 70 | `ois.readObject()` | KT-SEC004 (Unsafe Deserialization) | Error |
| 78 | `val random = Random()` | KT-SEC005 (Insecure Random) | Warning |
| 94 | `"(a+)+"` | KT-SEC006 (Regex DoS) | Warning |
| 103 | `val inputStream = FileInputStream(file)` | KT-SEC007 (Resource Leak) | Warning |

**验证 Quick Fix**:
- 将光标放在警告上
- 按 `Alt+Enter` (Windows/Linux) 或 `Option+Enter` (macOS)
- 应看到自动修复选项，如 "Replace with SecureRandom"、"Wrap with 'use'" 等

#### 2. 验证可靠性规则 (Reliability)

打开 `ReliabilityAndNaming.kt`：

| 行号 | 代码 | 应触发的规则 | 预期严重程度 |
|-----|------|------------|------------|
| 14 | `e.printStackTrace()` | KT-EXC001 (printStackTrace) | Warning |

#### 3. 验证命名规范 (Naming)

| 行号 | 代码 | 应触发的规则 | 预期严重程度 |
|-----|------|------------|------------|
| 34 | `class naming_violations` | KT-NAME001 (Naming Convention) | Warning |
| 36 | `fun GetUserData()` | KT-NAME001 (Naming Convention) | Warning |
| 42 | `const val maxSize = 100` | KT-NAME001 (Naming Convention) | Warning |

**验证 Rename Quick Fix**:
- 在 `naming_violations` 上按 `Alt+Enter`
- 选择 "Rename to 'NamingViolations'"
- 类名应自动更正

#### 4. 验证可维护性规则 (Maintainability)

打开 `MaintainabilityViolations.kt`：

| 行号 | 代码 | 应触发的规则 | 预期严重程度 |
|-----|------|------------|------------|
| 11-16 | 被注释掉的代码 | KT-CODE001 (Commented Code) | Warning |
| 32-35 | 中文注释 | KT-CHN001 (Chinese in Comments) | Warning |

#### 5. 验证配置系统

1. **创建项目配置**:
   ```bash
   cat > ~/drj-test-project/.drj.yml << 'EOF'
   version: "1.0"
   rules:
     KT-CHN001:
       enabled: false
     KT-SEC001:
       severity: error
   EOF
   ```

2. **重启 IDE 或等待自动重载**

3. **验证效果**:
   - 中文注释不再高亮 (KT-CHN001 已禁用)
   - 硬编码密码显示为 Error 而不是 Warning

---

## 发布到 JetBrains 市场

### 前提条件

1. 拥有 [JetBrains Hub](https://hub.jetbrains.com/) 账号
2. 账号已验证邮箱
3. 接受开发者协议

### 发布步骤

#### 1. 准备发布

```bash
# 确保所有测试通过
./gradlew test

# 构建最终分发包
./gradlew buildPlugin
```

#### 2. 登录 JetBrains Marketplace

访问 https://plugins.jetbrains.com/ 并登录

#### 3. 上传插件

1. 点击 **Upload Plugin**
2. 填写插件信息：
   - **Name**: Lenovo DRJ Kotlin Analyzer
   - **ID**: com.lenovo.drj.kotlin (必须与 plugin.xml 一致)
   - **Category**: Inspection (或 Code Tools)
   - **License**: 选择合适的许可证

3. 上传 `build/distributions/*.zip` 文件

4. 填写详细描述（可基于 README.md）

#### 4. 设置兼容性

在插件页面设置：
- **Since Build**: 233 (IntelliJ IDEA 2023.3)
- **Until Build**: 243.* (IntelliJ IDEA 2024.3)

#### 5. 等待审核

JetBrains 通常会在 1-2 个工作日内完成审核

### 自动发布（CI/CD）

通过 Gradle 自动发布：

```bash
# 设置发布 token
export PUBLISH_TOKEN=your_token_here

# 自动发布
./gradlew publishPlugin
```

---

## Android Studio 测试

### 特殊注意事项

1. **Android Studio 基于 IntelliJ IDEA**，完全兼容此插件

2. **测试步骤**:
   - 安装 Android Studio Hedgehog (2023.1.1) 或更新版本
   - 按上述安装步骤安装插件
   - 创建新的 Android 项目或使用现有项目

3. **Android 特定场景**:
   ```kotlin
   // Android 开发中常见违规示例
   class AndroidSecurityIssues {
       
       // ❌ 硬编码 API Key
       val apiKey = "AIzaSyA1234567890abcdef"
       
       // ❌ SQL Injection in Room
       @Query("SELECT * FROM users WHERE name = :name")
       fun searchUsers(name: String): List<User>
       
       // ❌ 不安全的 SharedPreferences
       fun saveToken(token: String) {
           val prefs = context.getSharedPreferences("secrets", Context.MODE_PRIVATE)
           prefs.edit().putString("token", token).apply()
       }
   }
   ```

---

## 调试技巧

### 查看插件日志

沙盒 IDE 的日志位置：
```
build/idea-sandbox/system/log/idea.log
```

### 启用详细日志

在 `Help → Diagnostic Tools → Debug Log Settings` 中添加：
```
#com.lenovo.drj.kotlin:all
```

### 检查 Inspection 是否启用

1. `Settings → Editor → Inspections`
2. 搜索 "DRJ" 或具体规则 ID
3. 确保勾选启用

### 清理并重建

```bash
# 清理所有构建产物
./gradlew clean

# 重新构建
./gradlew buildPlugin
```

---

## 常见问题 FAQ

**Q: 插件安装后不生效**
A: 
1. 检查插件是否启用（Settings → Plugins）
2. 检查 Inspection 是否启用（Settings → Inspections）
3. 尝试重启 IDE
4. 检查文件是否被排除在检查范围外

**Q: 某些规则没有触发**
A:
1. 检查规则是否被禁用（.drj.yml 或 IDE 设置）
2. 检查文件是否在正确的范围内（源文件 vs 测试文件）
3. 查看日志是否有异常

**Q: 如何临时禁用某个规则**
A:
方法一：在项目根目录创建 `.drj.yml`
```yaml
rules:
  KT-CHN001:
    enabled: false
```

方法二：在 IDE 设置中禁用（Settings → Inspections）

**Q: 支持哪些 IDE 版本**
A:
- IntelliJ IDEA Community/Ultimate 2023.3+
- Android Studio Iguana 2023.2.1+
- 其他基于 IntelliJ 的 IDE（需测试）

---

## 下一步建议

1. **运行完整测试套件**:
   ```bash
   ./gradlew test
   ```

2. **验证插件兼容性**:
   ```bash
   ./gradlew verifyPlugin
   ```

3. **尝试新规则开发**: 使用 @DrjRule 注解添加新规则

4. **自定义配置**: 创建适合你项目的 `.drj.yml`

---

## 参考资源

- [IntelliJ Platform SDK - Plugin Development](https://plugins.jetbrains.com/docs/intellij/)
- [Kotlin PSI Documentation](https://kotlin.github.io/analysis-api/kotlin-psi-guide.html)
- [JetBrains Marketplace Guidelines](https://plugins.jetbrains.com/docs/marketplace/)
