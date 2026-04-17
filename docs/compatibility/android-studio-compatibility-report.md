# Lenovo DRJ Kotlin Analyzer — Android Studio 兼容性报告

> 版本: 1.0.1
> 日期: 2026-04-16
> 构建产物: `build/distributions/lenovo-drj-kotlin-1.0.1.zip`

---

## 1. Android Studio 与 IntelliJ Platform 的关系

Android Studio 是基于 IntelliJ IDEA Community Edition 的定制 IDE。每个 Android Studio 版本对应一个特定的 IntelliJ Platform branch。

### 1.1 版本映射

| Android Studio 版本 | 代号 | IntelliJ Branch | 对应 IntelliJ IDEA 版本 | 在 sinceBuild(242)~untilBuild(261.*) 范围内 |
|---|---|---|---|---|
| 2024.2.x | Ladybug | 242 | 2024.2 | 是 |
| 2024.2.2 | Ladybug Feature Drop | 242 | 2024.2 | 是 |
| 2024.3.x | Meerkat | 243 | 2024.3 | 是 |
| 2024.3.2 | Meerkat Feature Drop | 243 | 2024.3 | 是 |
| 2025.1.x | Narwhal | 251 | 2025.1 | 是 |
| 2025.3.x | Panda | 253 | 2025.3 | 是 |

结论: 所有当前主流 Android Studio 版本均在插件声明的 `sinceBuild`~`untilBuild` 范围内。

---

## 2. 核心依赖项兼容分析

### 2.1 平台模块依赖

| 依赖模块 | IntelliJ IDEA 提供 | Android Studio 提供 | 兼容性 |
|---|---|---|---|
| `com.intellij.modules.platform` | 是 | 是 | 兼容 |
| `com.intellij.modules.lang` | 是 | 是 | 兼容 |
| `org.jetbrains.kotlin` | 是 (bundled) | 是 (bundled) | **需注意版本差异** |

插件**不**依赖以下 Android Studio 专属模块:
- `com.android.tools.idea` (Android Plugin)
- `com.intellij.modules.androidstudio` (AS 专属模块)
- `org.jetbrains.android` (Android 语言支持)

结论: 插件仅依赖通用平台模块，**理论上完全兼容 Android Studio**。

### 2.2 Kotlin 插件差异

Android Studio 捆绑的 Kotlin 插件 (`org.jetbrains.kotlin`) 版本可能与同 branch 的 IntelliJ IDEA 不同:

| IDE | Branch 242 Kotlin 插件 | K1/K2 支持 |
|---|---|---|
| IntelliJ IDEA 2024.2 | Kotlin Plugin (K1 默认) | K1 + K2 Beta |
| Android Studio Ladybug 2024.2 | Kotlin Plugin (K1 默认) | K1 + K2 Beta |

DRJ 插件使用的 Kotlin PSI API (`KtVisitorVoid`, `KtFile`, `KtExpression` 等) 属于 Kotlin 前端 PSI 层，在 K1/K2 模式间共享，不受 Kotlin 插件内部实现差异影响。

### 2.3 第三方运行时库

| 库 | 版本 | Android Studio 内是否已存在 | 冲突风险 |
|---|---|---|---|
| `org.reflections:reflections` | 0.10.2 | 否 | 低 — 插件 ClassLoader 隔离 |
| `org.yaml:snakeyaml` | 2.2 | 可能 (Android Gradle Plugin 依赖) | 低 — 插件和 AGP 运行在不同 ClassLoader |

IntelliJ 平台的插件 ClassLoader 隔离机制确保每个插件的 `lib/` 目录下的依赖独立加载，与宿主 IDE 或其他插件的同名库不冲突。

---

## 3. Android Studio 特有风险分析

### 3.1 Inspection 分组冲突

**风险**: 低

DRJ 插件将所有 inspection 注册在 `groupPath="Kotlin"` 下的自定义子组中:
- `Lenovo DRJ Localization`
- `Lenovo DRJ Security`
- `Lenovo DRJ Reliability`
- `Lenovo DRJ Maintainability`
- `Lenovo DRJ Naming`

Android Studio 在 `Kotlin` 分组下有额外的 Android Lint 集成检查。由于 DRJ 使用了明确的 `Lenovo DRJ` 前缀，不会与 Android Lint 的 Kotlin 检查产生命名冲突。

### 3.2 项目结构差异

**风险**: 低

Android 项目典型结构:
```
project/
├── app/
│   ├── src/main/kotlin/
│   └── build.gradle.kts
├── feature-module/
│   └── src/main/kotlin/
├── buildSrc/
├── build.gradle.kts
└── .drj.yml          ← 项目根目录配置
```

DRJ 插件的 `.drj.yml` 配置加载逻辑 (`DrjConfigFileListener` + `YamlConfigurationLoader`) 从项目根目录读取配置。在 Android 多模块项目中:
- `.drj.yml` 放在**项目根目录**即可覆盖所有模块
- Inspection 运行在每个 Kotlin 文件上，不受模块边界影响
- `allowChineseInTestFiles` 的测试文件路径检测 (`/test/`、`/androidtest/`) 已兼容 Android 测试目录

### 3.3 Android 专属编码场景覆盖

DRJ 当前规则对 Android 开发的适用性:

| 规则 | Android 场景 | 适用性 |
|---|---|---|
| KT-SEC001 硬编码密钥 | API Key、Firebase Key 硬编码在代码中 | **高度适用** |
| KT-SEC002 路径遍历 | 文件操作使用外部 Intent 数据 | 适用 |
| KT-SEC003 SQL 注入 | Room `@RawQuery`、直接 SQLite 操作 | 适用 (不覆盖 Room `@Query` 注解方式) |
| KT-SEC004 不安全反序列化 | Intent extras 的 ObjectInputStream 反序列化 | 适用 |
| KT-SEC005 不安全随机数 | 生成 token/session/加密 IV | 适用 |
| KT-SEC006 ReDoS | 用户输入的正则匹配 | 适用 |
| KT-SEC007 资源泄漏 | Cursor、InputStream 未关闭 | 适用 (未覆盖 Android 特有类型如 `Cursor`) |
| KT-EXC001 printStackTrace | catch 块中直接打印堆栈 | **高度适用** |
| KT-CODE001 注释代码 | 被注释掉的代码 | 适用 |
| KT-CHN001 中文注释 | 国际化团队协作 | 适用 |
| KT-NAME001 命名规范 | Kotlin 命名约定 | 适用 |

### 3.4 未覆盖的 Android 特有场景（改进建议）

以下场景目前不在检测范围内，未来可考虑扩展:

1. **Android `Cursor` 资源泄漏**: `ContentResolver.query()` 返回的 `Cursor` 未关闭
   - 可通过在 `PatternUtils.CLOSEABLE_TYPES` 中添加 `Cursor` 支持
2. **Room `@RawQuery` 注入**: Room 的 `@RawQuery` 注解允许动态 SQL
3. **SharedPreferences 敏感数据存储**: 将 token/密码存储在未加密的 SharedPreferences 中
4. **WebView JavaScript 注入**: `WebView.loadUrl("javascript:...")` 的安全风险

---

## 4. 测试验证状态

| Android Studio 版本 | Branch | 自动化测试 | 手动验证 | 状态 |
|---|---|---|---|---|
| Ladybug 2024.2.x | 242 | 与 IntelliJ 2024.2.6 共享 (73/73 通过) | 未执行 | **理论兼容** |
| Meerkat 2024.3.x | 243 | 未执行 | 未执行 | **待验证** |
| Narwhal 2025.1.x | 251 | 未执行 | 未执行 | **待验证** |
| Panda 2025.3.x | 253 | 未执行 | 未执行 | **待验证** |

---

## 5. 手动验证流程

### 5.1 安装验证

1. 卸载旧版 DRJ 插件
2. `File → Invalidate Caches and Restart`
3. `Settings → Plugins → 齿轮图标 → Install Plugin from Disk...`
4. 选择 `lenovo-drj-kotlin-1.0.1.zip`，重启 IDE

### 5.2 功能验证

1. 打开 `Settings → Editor → Inspections`，搜索 `KtSec001`、`KtSec003`、`KtName001`，确认可见
2. 创建 Android 项目或打开现有项目
3. 在 `src/main/kotlin/` 下创建以下测试文件:

```kotlin
class AndroidTestFile {
    // KT-SEC001: 应触发
    val apiKey = "AIzaSyA1234567890abcdef"

    // KT-SEC003: 应触发
    fun query(db: android.database.sqlite.SQLiteDatabase, input: String) {
        db.rawQuery("SELECT * FROM users WHERE name = '$input'", null)
    }

    // KT-EXC001: 应触发
    fun riskyCall() {
        try { throw Exception() } catch (e: Exception) { e.printStackTrace() }
    }

    // KT-NAME001: 应触发
    fun GetUserData() {}
}
```

4. 确认以下检查消息出现:
   - `[KT-SEC001] Variable 'apiKey' may contain hardcoded sensitive information`
   - `[KT-SEC003] Potential SQL injection: string concatenation in SQL query`
   - `[KT-EXC001] Use logging framework instead of printStackTrace()`
   - `[KT-NAME001] 'GetUserData' does not follow camelCase naming convention`

5. 检查 `Help → Show Log in Explorer/Finder` 中无 `PluginException` for `com.lenovo.drj.kotlin`

### 5.3 验证记录模板

| Android Studio | Build | 安装 | Inspections 可搜索 | SEC001 | SEC003 | EXC001 | NAME001 | K2 告警 | PluginException | 备注 |
|---|---|---|---|---|---|---|---|---|---|---|
| Ladybug 2024.2 |  |  |  |  |  |  |  |  |  |  |
| Meerkat 2024.3 |  |  |  |  |  |  |  |  |  |  |
| Narwhal 2025.1 |  |  |  |  |  |  |  |  |  |  |

---

## 6. 结论与建议

### 兼容性结论

| 维度 | 评估 | 信心度 |
|---|---|---|
| 平台模块依赖 | 完全兼容 — 仅依赖通用模块 | 高 |
| Kotlin PSI API | 兼容 — 使用前端 PSI，不依赖 K1/K2 内部 API | 中高 |
| 第三方库冲突 | 低风险 — ClassLoader 隔离机制保护 | 高 |
| Inspection 注册 | 兼容 — 使用 `Lenovo DRJ` 前缀避免冲突 | 高 |
| 配置系统 | 兼容 — `.drj.yml` 从项目根目录加载，支持多模块 | 高 |
| Android 特有场景 | 部分覆盖 — 核心安全规则适用，缺少 Android 专属类型检测 | 中 |

### 建议

1. **优先在 Android Studio Ladybug (2024.2) 上完成手动验证** — 与当前基准平台同 branch，兼容概率最高
2. **后续在 Meerkat (2024.3) 上验证 K2 模式** — 确认 K2 默认模式下所有规则正常
3. **考虑扩展 `CLOSEABLE_TYPES` 列表** — 添加 Android 特有的 `Cursor`、`TypedArray` 等可关闭资源
4. **在 `.drj.yml` 全局配置中添加 Android 友好的默认值** — 如将 `androidtest/` 加入测试文件排除路径（已实现）
