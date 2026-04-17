# DRJ Kotlin Analyzer 架构改进设计文档

> 基于现有架构的渐进式改进方案
> 版本: 1.0
> 日期: 2026-04-13

---

## 1. 概述

### 1.1 当前现状

DRJ Kotlin Analyzer 是一款为 IntelliJ IDEA 和 Android Studio 开发的 Kotlin 静态分析插件，目前已实现：
- 11 条代码检查规则（安全、可靠性、命名规范等）
- QuickFix 自动修复功能
- 基础设置面板
- 国际化支持

### 1.2 目标愿景

参考 Roslyn Analyzer 的设计理念，实现：
- **单一职责**：一处定义规则，自动完成注册和文档生成
- **灵活配置**：支持项目级和全局级配置，类似 `.editorconfig`
- **测试驱动**：标准化的测试数据格式，批量验证
- **可扩展性**：清晰的架构分层，支持未来迁移到 K2 编译器

---

## 2. 架构设计

### 2.1 整体架构图

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              应用层 (Application)                             │
├─────────────────────────────────────────────────────────────────────────────┤
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                     规则引擎层 (Rule Engine)                         │   │
│  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐               │   │
│  │  │  RuleScanner │  │ RuleRegistry │  │RuleExecutor  │               │   │
│  │  │  (注解扫描)   │  │  (规则注册)  │  │ (规则执行)   │               │   │
│  │  └──────────────┘  └──────────────┘  └──────────────┘               │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
├─────────────────────────────────────────────────────────────────────────────┤
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                     规则定义层 (Rule Definition)                     │   │
│  │                                                                     │   │
│  │  ┌─────────────────────────────────────────────────────────────┐   │   │
│  │  │                  @DrjRule 注解                               │   │   │
│  │  │  ┌─────────┐ ┌──────────┐ ┌───────────┐ ┌──────────────┐    │   │   │
│  │  │  │  id     │ │ category │ │ severity  │ │   metadata   │    │   │   │
│  │  │  └─────────┘ └──────────┘ └───────────┘ └──────────────┘    │   │   │
│  │  └─────────────────────────────────────────────────────────────┘   │   │
│  │                                                                     │   │
│  │  ┌─────────────────────────────────────────────────────────────┐   │   │
│  │  │            AbstractDrjInspection (基类)                      │   │   │
│  │  │  ├─ RuleMetadata getMetadata()                               │   │   │
│  │  │  ├─ List<Diagnostic> analyze(AnalysisContext)                │   │   │
│  │  │  └─ List<QuickFix> getQuickFixes(Diagnostic)                 │   │   │
│  │  └─────────────────────────────────────────────────────────────┘   │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
├─────────────────────────────────────────────────────────────────────────────┤
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                     配置管理层 (Configuration)                       │   │
│  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐               │   │
│  │  │ GlobalConfig │  │ProjectConfig │  │ EditorConfig │               │   │
│  │  │  (全局设置)   │  │  (项目设置)   │  │ (文件配置)    │               │   │
│  │  └──────────────┘  └──────────────┘  └──────────────┘               │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
├─────────────────────────────────────────────────────────────────────────────┤
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                     分析引擎层 (Analysis Engine)                     │   │
│  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐               │   │
│  │  │ PSI Analyzer │  │UAST Analyzer │  │ FIR Analyzer │               │   │
│  │  │ (当前使用)   │  │ (Java兼容)   │  │ (K2编译器)   │               │   │
│  │  └──────────────┘  └──────────────┘  └──────────────┘               │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
├─────────────────────────────────────────────────────────────────────────────┤
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                     基础设施层 (Infrastructure)                      │   │
│  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐               │   │
│  │  │ PatternUtils │  │  PsiUtils    │  │ MessageBundle│               │   │
│  │  │ (模式匹配)   │  │ (AST工具)    │  │  (国际化)    │               │   │
│  │  └──────────────┘  └──────────────┘  └──────────────┘               │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 2.2 核心组件说明

#### 2.2.1 @DrjRule 注解

替代现有的 `plugin.xml` 手动注册方式。

```kotlin
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class DrjRule(
    /** 规则唯一标识，如 "KT-SEC001" */
    val id: String,
    
    /** 规则分类 */
    val category: RuleCategory,
    
    /** 严重级别 */
    val severity: Severity = Severity.WARNING,
    
    /** 默认是否启用 */
    val enabledByDefault: Boolean = true,
    
    /** 描述资源键名（用于国际化） */
    val descriptionKey: String = "",
    
    /** 标签，用于过滤和分类 */
    val tags: Array<String> = [],
    
    /** 修复建议键名 */
    val quickFixKey: String = "",
    
    /** 不符合规范的代码示例 */
    val badExample: String = "",
    
    /** 符合规范的代码示例 */
    val goodExample: String = ""
)
```

#### 2.2.2 RuleRegistry 规则注册中心

管理所有规则的注册、查询和生命周期。

```kotlin
interface RuleRegistry {
    /** 注册单个规则 */
    fun register(rule: DrjRuleDescriptor)
    
    /** 批量扫描并注册所有带 @DrjRule 注解的类 */
    fun scanAndRegister(packageName: String)
    
    /** 根据ID获取规则 */
    fun getRule(id: String): DrjRuleDescriptor?
    
    /** 获取指定分类的所有规则 */
    fun getRulesByCategory(category: RuleCategory): List<DrjRuleDescriptor>
    
    /** 获取当前项目启用的所有规则 */
    fun getEnabledRules(project: Project): List<DrjRuleDescriptor>
    
    /** 获取所有规则 */
    fun getAllRules(): List<DrjRuleDescriptor>
}

data class DrjRuleDescriptor(
    val id: String,
    val category: RuleCategory,
    val severity: Severity,
    val enabledByDefault: Boolean,
    val implementationClass: Class<out AbstractDrjInspection>,
    val metadata: RuleMetadata
)
```

#### 2.2.3 配置系统

三层配置优先级（高到低）：
1. **文件级配置** (`.drj.yml` / `.drj.yaml`)
2. **项目级配置** (IDE 设置)
3. **全局配置** (默认设置)

```kotlin
// 配置接口
data class DrjConfiguration(
    val rules: Map<String, RuleConfiguration>,
    val globalSettings: GlobalSettings
)

data class RuleConfiguration(
    val enabled: Boolean? = null,      // null 表示使用默认值
    val severity: Severity? = null,
    val customPatterns: List<String> = emptyList(),
    val options: Map<String, Any> = emptyMap()  // 规则特定选项
)

// YAML 配置示例
// .drj.yml
```yaml
version: "1.0"

# 全局设置
global:
  allowChineseInTestFiles: true

# 规则配置
rules:
  KT-SEC001:
    enabled: true
    severity: error
    customPatterns:
      - "passwd"
      - "secretKey"
      - "privateToken"
  
  KT-NAME001:
    enabled: true
    severity: warning
    options:
      strictMode: true
```
```

---

## 3. 改进方案详细设计

### 3.1 Phase 1: 注解驱动注册（优先级：高）

#### 目标
消除 `plugin.xml` 的手动维护，实现代码即配置。

#### 实现方案

1. **创建 @DrjRule 注解**
   ```kotlin
   // src/main/kotlin/com/lenovo/drj/kotlin/framework/annotation/DrjRule.kt
   ```

2. **创建 RuleScanner 扫描器**
   ```kotlin
   // src/main/kotlin/com/lenovo/drj/kotlin/framework/registry/RuleScanner.kt
   // 使用反射扫描指定包下的所有 @DrjRule 注解
   ```

3. **修改 AbstractDrjInspection**
   ```kotlin
   abstract class AbstractDrjInspection : AbstractKotlinInspection() {
       abstract val ruleAnnotation: DrjRule
       
       // 自动生成 shortName，不需要子类实现
       override fun getShortName(): String = generateShortName(ruleAnnotation.id)
   }
   ```

4. **创建 PluginStartupActivity**
   ```kotlin
   // 在 IDE 启动时自动扫描并注册规则
   class DrjPluginStartupActivity : StartupActivity {
       override fun runActivity(project: Project) {
           RuleRegistry.getInstance().scanAndRegister("com.lenovo.drj.kotlin.inspections")
       }
   }
   ```

#### 向后兼容
- 现有手动注册的方式继续支持
- 新规则推荐使用注解方式
- `plugin.xml` 中只保留少量框架注册，具体规则由代码注册

---

### 3.2 Phase 2: 配置系统增强（优先级：高）

#### 目标
支持项目级配置，类似 `.editorconfig`，可以按项目定制规则。

#### 实现方案

1. **配置加载器**
   ```kotlin
   interface ConfigurationLoader {
       fun load(project: Project): DrjConfiguration
       fun loadFromFile(file: VirtualFile): DrjConfiguration?
   }
   
   class YamlConfigurationLoader : ConfigurationLoader {
       override fun load(project: Project): DrjConfiguration {
           // 查找项目根目录下的 .drj.yml
           // 解析 YAML 配置
       }
   }
   ```

2. **配置合并器**
   ```kotlin
   class ConfigurationMerger {
       fun merge(
           fileConfig: DrjConfiguration?,    // .drj.yml
           projectConfig: DrjConfiguration?,  // IDE 项目设置
           globalConfig: DrjConfiguration     // 默认设置
       ): DrjConfiguration {
           // 优先级：file > project > global
       }
   }
   ```

3. **文件监听器**
   ```kotlin
   // 监听 .drj.yml 文件变化，自动重新加载配置
   class DrjConfigFileListener : BulkFileListener {
       override fun after(events: List<VFileEvent>) {
           events.filter { it.path.endsWith(".drj.yml") }
                 .forEach { reloadConfiguration() }
       }
   }
   ```

---

### 3.3 Phase 3: 文档自动生成（优先级：中）

#### 目标
通过代码中的注解和注释，自动生成：
- README.md 规则列表
- 网页文档
- IDE 帮助提示

#### 实现方案

1. **文档生成器**
   ```kotlin
   class DocumentationGenerator {
       fun generateReadme(rules: List<DrjRuleDescriptor>): String
       fun generateHtmlDocs(rules: List<DrjRuleDescriptor>): String
   }
   ```

2. **Gradle 任务**
   ```kotlin
   // build.gradle.kts
   tasks.register<GenerateDocsTask>("generateDocs") {
       outputDir = file("docs/generated")
       rulesPackage = "com.lenovo.drj.kotlin.inspections"
   }
   ```

3. **生成的 README 格式**
   ```markdown
   ## 规则列表
   
   ### Security (7 rules)
   
   | ID | 名称 | 严重级别 | 描述 |
   |----|------|----------|------|
   | KT-SEC001 | 硬编码敏感信息 | Warning | 检测到可能的硬编码密码或 API Key |
   
   #### KT-SEC001 详情
   
   **问题代码示例：**
   ```kotlin
   val password = "MySecretPassword123"
   ```
   
   **推荐写法：**
   ```kotlin
   val password = System.getenv("DB_PASSWORD")
   ```
   ```

---

### 3.4 Phase 4: 测试框架标准化（优先级：中）

#### 目标
建立标准化的测试数据格式，支持批量测试和回归测试。

#### 实现方案

1. **测试数据目录结构**
   ```
   src/test/fixtures/
   ├── inspections/
   │   ├── SEC001_HardcodedSecrets/
   │   │   ├── test1/
   │   │   │   ├── Input.kt           # 测试输入
   │   │   │   ├── Expected.json      # 期望的警告信息
   │   │   │   └── Fixed.kt           # QuickFix 后的结果（可选）
   │   │   └── test2/
   │   │       ├── Input.kt
   │   │       └── Expected.json
   │   ├── SEC002_PathTraversal/
   │   └── ...
   ```

2. **Expected.json 格式**
   ```json
   {
     "inspectionId": "KT-SEC001",
     "problems": [
       {
         "line": 3,
         "column": 5,
         "message": "Hardcoded password detected: 'password'",
         "severity": "WARNING"
       }
     ]
   }
   ```

3. **批量测试运行器**
   ```kotlin
   class FixtureBasedTest : LightPlatformCodeInsightFixtureTestCase() {
       @Test
       fun testAllFixtures() {
           val fixtures = loadAllFixtures("src/test/fixtures/inspections")
           fixtures.forEach { fixture ->
               runSingleTest(fixture)
           }
       }
   }
   ```

4. **新增测试的简化方式**
   ```kotlin
   // 只需要提供数据文件，不需要写测试代码
   // tests 自动发现所有 fixtures 目录下的测试用例
   ```

---

## 4. 数据流设计

### 4.1 规则注册流程

```
┌──────────────┐     ┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│ IDE 启动      │────▶│ RuleScanner  │────▶│ 扫描 @DrjRule │────▶│ RuleRegistry │
└──────────────┘     └──────────────┘     └──────────────┘     └──────────────┘
                                                                         │
                                                                         ▼
┌──────────────┐     ┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│ 规则可用      │◀────│ Inspection   │◀────│ 动态注册到   │◀────│ 创建描述符   │
│              │     │ Manager      │     │ IDE          │     │              │
└──────────────┘     └──────────────┘     └──────────────┘     └──────────────┘
```

### 4.2 代码分析流程

```
┌──────────────┐     ┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│ 用户编辑代码  │────▶│ IDE 触发检查  │────▶│ 获取启用的   │────▶│ 加载配置     │
└──────────────┘     └──────────────┘     │ 规则列表     │     │ (.drj.yml)   │
                                          └──────────────┘     └──────────────┘
                                                                         │
                                    ┌────────────────────────────────────┘
                                    ▼
                          ┌──────────────┐
                          │ 执行规则检查  │
                          │ (PSI Visitor)│
                          └──────────────┘
                                    │
                                    ▼
                          ┌──────────────┐
                          │ 报告问题     │
                          │ (QuickFix)   │
                          └──────────────┘
```

---

## 5. 接口设计

### 5.1 规则开发接口（面向规则开发者）

```kotlin
// 最简单的规则实现
@DrjRule(
    id = "KT-SEC001",
    category = RuleCategory.SECURITY,
    severity = Severity.WARNING,
    descriptionKey = "inspection.sec001.description",
    tags = ["security", "secret", "hardcoded"],
    badExample = """
        val password = "MySecretPassword123"
    """,
    goodExample = """
        val password = System.getenv("DB_PASSWORD")
    """
)
class HardcodedSecretsInspection : AbstractDrjInspection() {
    
    override fun buildVisitor(
        holder: ProblemsHolder, 
        isOnTheFly: Boolean
    ): KtVisitorVoid {
        return object : KtVisitorVoid() {
            override fun visitProperty(property: KtProperty) {
                // 检查逻辑
                if (isHardcodedSecret(property)) {
                    holder.registerProblem(
                        property.nameIdentifier ?: property,
                        getDisplayName()
                    )
                }
            }
        }
    }
}
```

### 5.2 配置接口（面向用户）

```yaml
# .drj.yml - 放在项目根目录
version: "1.0"

rules:
  # 禁用不需要的规则
  KT-CHN001:
    enabled: false
  
  # 调整严重级别
  KT-SEC001:
    severity: error
    customPatterns:
      - "myCustomSecretPattern"
  
  # 规则特定配置
  KT-NAME001:
    severity: warning
    options:
      strictMode: true
      allowedPrefixes: ["m", "s"]
```

---

## 6. 兼容性设计

### 6.1 与现有代码兼容

| 现有组件 | 兼容性策略 |
|---------|-----------|
| `plugin.xml` 手动注册 | 继续支持，标记为 `@Deprecated` |
| `AbstractDrjInspection` | 保留，添加新属性，不破坏子类 |
| `DrjInspectionSettings` | 保留，逐步迁移到新配置系统 |
| 现有测试 | 保留，新增 FixtureBasedTest 并行运行 |

### 6.2 版本演进路线

```
v1.x (当前)
  └── 手动 plugin.xml 注册
  └── 基础配置系统
      │
      ▼
v2.0 (Phase 1+2)
  └── @DrjRule 注解注册（推荐）
  └── .drj.yml 配置支持
  └── plugin.xml 仍兼容
      │
      ▼
v3.0 (Phase 3+4)
  └── 文档自动生成
  └── 标准化测试框架
  └── K2 编译器支持（可选）
```

---

## 7. 性能考虑

### 7.1 规则扫描性能

- **编译期处理**：使用 Kotlin Symbol Processing (KSP) 在编译期生成注册代码，避免运行时反射扫描
- **懒加载**：首次使用时才扫描规则，不影响 IDE 启动速度
- **缓存**：扫描结果缓存，避免重复反射

### 7.2 分析性能

- **增量分析**：只分析变更的文件
- **并行执行**：独立的规则可以并行执行
- **提前终止**：严重错误可以跳过后续检查

---

## 8. 测试策略

### 8.1 测试金字塔

```
       ┌──────────────┐
       │   E2E Tests  │  (少量，关键流程)
       │  (5%)        │
       ├──────────────┤
       │  Integration │  (中等，规则组合)
       │   Tests      │
       │  (25%)       │
       ├──────────────┤
       │   Unit Tests │  (大量，单个规则)
       │  (70%)       │
       └──────────────┘
```

### 8.2 具体测试方案

1. **单元测试**：每个规则的独立测试
2. **集成测试**：规则之间的相互影响
3. **E2E 测试**：完整用户使用流程
4. **回归测试**：所有 fixtures 自动运行

---

## 9. 风险评估

| 风险 | 影响 | 概率 | 缓解措施 |
|-----|------|------|---------|
| 注解扫描性能问题 | 高 | 中 | 使用编译期代码生成 (KSP) |
| K2 编译器 PSI 变化 | 高 | 中 | 抽象分析引擎层，支持多种后端 |
| 配置格式不兼容 | 中 | 低 | 版本化配置，提供迁移工具 |
| 向后兼容性问题 | 中 | 中 | 渐进式迁移，保留旧接口 |

---

## 10. 成功标准

1. **功能完成度**
   - [ ] @DrjRule 注解可用，替代 100% plugin.xml 注册
   - [ ] .drj.yml 配置支持所有规则的开关和参数调整
   - [ ] 文档生成器可以生成完整的规则文档
   - [ ] 测试框架支持 fixtures 方式编写测试

2. **质量指标**
   - [ ] 单元测试覆盖率 > 80%
   - [ ] 现有功能零回归
   - [ ] IDE 启动时间增加 < 100ms

3. **用户体验**
   - [ ] 新增规则只需要修改 1 个文件
   - [ ] 配置变更即时生效，无需重启 IDE
   - [ ] 文档自动同步代码变更

---

## 附录 A: 术语表

| 术语 | 解释 |
|-----|------|
| PSI | Program Structure Interface，IntelliJ 的代码语法树 |
| UAST | Universal AST，支持多语言的统一语法树 |
| FIR | Frontend IR，Kotlin K2 编译器的新前端 |
| KSP | Kotlin Symbol Processing，Kotlin 的编译期代码生成工具 |
| QuickFix | IDE 中按 Alt+Enter 提供的自动修复建议 |
| Inspection | IntelliJ 平台的代码检查机制 |

## 附录 B: 参考资源

- [IntelliJ Platform SDK - Inspections](https://plugins.jetbrains.com/docs/intellij/code-inspections.html)
- [Roslyn Analyzer Design](https://github.com/dotnet/roslyn/blob/main/docs/analyzers/Analyzer%20Architecture.md)
- [Kotlin PSI 文档](https://kotlin.github.io/analysis-api/kotlin-psi-guide.html)
- [K2 编译器迁移指南](https://kotlinlang.org/docs/k2-compiler-migration-guide.html)
