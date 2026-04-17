# Lenovo DRJ Kotlin Analyzer — IntelliJ IDEA 多版本兼容性报告

> 版本: 1.0.1
> 日期: 2026-04-16
> 构建产物: `build/distributions/lenovo-drj-kotlin-1.0.1.zip`

---

## 1. 插件核心依赖项总表

### 1.1 运行时依赖

| 依赖项 | 版本 | 用途 | 风险等级 | 说明 |
|---|---|---|---|---|
| `com.intellij.modules.platform` | 随 IDE | IntelliJ 平台核心（PSI、Editor、Project Model） | 低 | 所有 IntelliJ 系 IDE 均提供 |
| `com.intellij.modules.lang` | 随 IDE | 语言支持框架（Inspection、QuickFix、Highlighting） | 低 | 所有 IntelliJ 系 IDE 均提供 |
| `org.jetbrains.kotlin` | 随 IDE 捆绑 | Kotlin PSI（`KtVisitorVoid`、`KtFile`、`KtExpression` 等） | **中** | K1/K2 模式切换可能影响 PSI 行为 |
| `org.reflections:reflections` | 0.10.2 | 运行时扫描 `@DrjRule` 注解发现规则 | 低 | 独立库，不依赖平台 API |
| `org.yaml:snakeyaml` | 2.2 | 解析 `.drj.yml` 项目配置文件 | 低 | 独立库，需注意 classloader 隔离 |

### 1.2 构建时依赖

| 依赖项 | 版本 | 说明 |
|---|---|---|
| `org.jetbrains.kotlin.jvm` (Kotlin 编译器) | 2.3.0 | 编译插件源码 |
| `org.jetbrains.intellij.platform` (Gradle 插件) | 2.11.0 | 构建、打包、验证 IntelliJ 插件 |
| Gradle | 8.13 | 构建工具 |
| JDK | 21 (`jvmToolchain(21)`) | 编译和运行时 JVM |
| `intellijIdeaCommunity` / `intellijIdea` | 2024.2.6 (默认) | 开发基准平台 |

### 1.3 plugin.xml 兼容性声明

```xml
<idea-version since-build="242" until-build="261.*"/>

<depends>com.intellij.modules.platform</depends>
<depends>com.intellij.modules.lang</depends>
<depends>org.jetbrains.kotlin</depends>

<extensions defaultExtensionNs="org.jetbrains.kotlin">
    <supportsKotlinPluginMode supportsK1="true" supportsK2="true"/>
</extensions>
```

- **sinceBuild=242**: IntelliJ IDEA 2024.2 及以上
- **untilBuild=261.\***: 最高支持 IntelliJ IDEA 2026.1.x
- **K1/K2**: 声明同时支持 K1 和 K2 Kotlin 插件模式

---

## 2. IntelliJ IDEA 版本兼容矩阵

### 2.1 版本映射表

| IntelliJ IDEA 版本 | Platform Branch | JDK 要求 | Kotlin 插件模式 | 在 sinceBuild~untilBuild 范围内 |
|---|---|---|---|---|
| 2024.2.x | 242 | 21 | K1 默认, K2 Beta 可选 | 是 |
| 2024.3.x | 243 | 21 | K2 稳定版, 默认开启 | 是 |
| 2025.1.x | 251 | 21 | K2 默认对所有用户开启 | 是 |
| 2025.2.x | 252 | 21 | K2 唯一推荐模式 | 是 |
| 2025.3.x | 253 | 21 | K1 正式废弃 | 是 |
| 2026.1.x | 261 | 21 | K2 Only (预期) | 是 |

### 2.2 测试验证状态

| IntelliJ IDEA 版本 | 自动化测试 | 手动验证 | 状态 | 备注 |
|---|---|---|---|---|
| **2024.2.6** (branch 242) | 73/73 通过 | — | **PASS** | 当前开发基准版本 |
| 2024.3.x (branch 243) | 未执行 | 未执行 | **待验证** | K2 默认开启，需验证 PSI 行为 |
| 2025.1.x (branch 251) | 未执行 | 未执行 | **待验证** | K2 全面默认 |
| 2025.2.6 (branch 252) | **编译失败** | — | **FAIL** | Kotlin metadata 版本冲突 |
| 2025.3.x (branch 253) | 未执行 | 未执行 | **待验证** | unified artifact 切换 |
| 2026.1 (branch 261) | **artifact 无法解析** | — | **BLOCKED** | 平台产物不可用 |

---

## 3. 已知问题和 Blockers

### 3.1 BLOCKER: Kotlin Metadata 版本不兼容 (2025.x)

**影响范围**: IntelliJ IDEA 2025.2.x 及以上

**现象**:
```
...ideaIC-2025.2.6... was compiled with an incompatible version of Kotlin.
The binary version of its metadata is 2.2.0, expected version is 1.9.0.
```

**根因分析**:

```
插件编译 (Kotlin 2.3.0) ──生成──> bytecode with metadata
                                      │
                                      ▼
IntelliJ 2025.x 平台 SDK ──包含──> Kotlin metadata 2.2.0 格式
                                      │
                                      ▼
                              编译阶段读取平台类时
                              发现 metadata 版本不匹配 → 编译失败
```

IntelliJ 2025.x 平台 SDK 的类文件使用 Kotlin 2.2.0 编译生成的 metadata，而插件项目的 Kotlin 编译器 (2.3.0) 在读取这些类时，可能因为 metadata 版本差异导致编译失败。这是 Kotlin 编译器向前兼容性的限制。

**修复方向**:
- 方案 A: 将 `kotlin-jvm` 版本降级到与目标平台匹配的版本
- 方案 B: 使用多版本构建策略，为不同平台线分别构建
- 方案 C: 等待 IntelliJ Platform Gradle Plugin 更新以自动处理兼容性

### 3.2 BLOCKED: IntelliJ 2026.1 Artifact 不可用

**影响范围**: IntelliJ IDEA 2026.1

**现象**: `Could not find idea:ideaIC:2026.1` 和 `Could not find idea:ideaIC:261.23567.28`

**根因**: 2026.1 平台 artifact 尚未发布到 Maven 仓库，或需要使用 unified artifact (`intellijIdea`) 而非 `intellijIdeaCommunity`。

**修复方向**:
- 升级 `org.jetbrains.intellij.platform` 到最新版 (2.14.0+)
- 确认是否需要使用 `intellijIdea()` 替代 `intellijIdeaCommunity()` (build.gradle.kts 已有分支逻辑)
- 待 2026.1 正式发布后重新验证

### 3.3 风险: K2 模式下 PSI 行为差异

**影响范围**: IntelliJ IDEA 2024.3+ (K2 默认)

**当前状态**: 插件使用 `KtVisitorVoid` 遍历 Kotlin PSI，这是 K1/K2 共享的前端 PSI 层，理论上无差异。但以下扩展函数的行为需要验证：

| 使用的 PSI API | 使用位置 | K2 风险 |
|---|---|---|
| `KtVisitorVoid.visitCallExpression` | 所有 inspection | 低 — 前端 PSI 不变 |
| `KtVisitorVoid.visitProperty` | SEC001, SEC005, SEC007, NAME001 | 低 |
| `KtStringTemplateExpression.entries` | SEC003, SEC006 | 低 — 字面量解析不依赖分析 |
| `PsiTreeUtil.collectElementsOfType` | CHN001, CODE001 | 低 — 通用 PSI 工具 |
| `KtDeclaration.hasModifier` | NAME001 | 低 — 语法层 API |

**结论**: 插件未使用任何 K2 Analysis API（如 `KtAnalysisSession`），仅使用前端 PSI 和通用 PsiTreeUtil，K2 兼容风险**较低**。但需要实际运行测试确认。

### 3.4 低风险: 第三方库 ClassLoader 冲突

**涉及库**: `snakeyaml:2.2`, `reflections:0.10.2`

IntelliJ 平台使用自有的 ClassLoader 隔离机制，每个插件有独立的 ClassLoader。但如果平台或其他插件也捆绑了同版本/不同版本的 snakeyaml 或 reflections，可能存在类加载冲突。

**缓解措施**: IntelliJ Platform Gradle Plugin 构建的插件 zip 将第三方依赖打包在插件自己的 `lib/` 目录中，由插件 ClassLoader 优先加载，通常不会冲突。

---

## 4. 建议的修复行动

### 优先级 P0 — 解决 2025.x 编译失败

1. 调研 Kotlin 编译器版本与 IntelliJ 2025.x 平台 metadata 的兼容矩阵
2. 尝试以下编译配置组合并验证：
   - `kotlin-jvm 2.1.x` + `platformVersion=2025.2.6`
   - `kotlin-jvm 2.2.x` + `platformVersion=2025.2.6`
3. 如果需要降级 Kotlin 编译器，确认插件代码是否使用了 2.3.0 特有语法

### 优先级 P1 — 补充 2024.3 (K2) 验证

1. 使用 `-PplatformVersion=2024.3` 运行全部 73 个测试
2. 重点关注 SEC006 (RegexDos) 和 SEC003 (SQL Injection) 的字符串模板解析
3. 如通过，确认 2024.2 ~ 2024.3 范围为"已验证兼容"

### 优先级 P2 — 升级构建工具链

1. 升级 `org.jetbrains.intellij.platform` 从 2.11.0 到 2.14.0+
2. 确认 `useUnifiedIntellijArtifact` 逻辑在新版 Gradle 插件下是否仍需要
3. 重新尝试 2026.1 artifact 解析

---

## 5. 下一步验证计划

| 步骤 | 命令 | 预期结果 |
|---|---|---|
| 1. 验证 2024.3 | `./gradlew cleanTest test -PplatformVersion=2024.3` | 73/73 通过 |
| 2. 验证 2025.1 | `./gradlew cleanTest test -PplatformVersion=2025.1` | 通过或定位具体失败 |
| 3. 降级 Kotlin 试 2025.2 | 修改 kotlin-jvm 版本后重试 `platformVersion=2025.2.6` | 编译通过 |
| 4. 升级 Gradle 插件试 2026.1 | 升级到 2.14.0 后重试 `platformVersion=2026.1` | artifact 可解析 |
| 5. 手动 UI 验证 | 在目标 IDE 中安装 zip 并打开 test-scenarios/ | 11 条规则均触发 |

---

## 附录: 插件 PSI API 使用清单

| Kotlin PSI 类 | 使用的检查规则 |
|---|---|
| `KtFile` | CHN001, CODE001 |
| `KtProperty` | SEC001, SEC005, SEC007, NAME001 |
| `KtCallExpression` | SEC002, SEC003, SEC004, SEC005, SEC006, SEC007, EXC001 |
| `KtDotQualifiedExpression` | SEC003, SEC004, SEC006, EXC001 |
| `KtBinaryExpression` | SEC002, SEC003 |
| `KtStringTemplateExpression` | SEC001, SEC003, SEC006 |
| `KtClass` | NAME001 |
| `KtObjectDeclaration` | NAME001 |
| `KtNamedFunction` | NAME001 |
| `KtPackageDirective` | NAME001 |
| `PsiComment` | CHN001, CODE001 |
