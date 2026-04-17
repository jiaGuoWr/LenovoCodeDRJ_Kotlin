# DRJ 插件安装后不出告警排查清单

当插件安装成功但在编辑器看不到 DRJ 告警时，按下面顺序排查。

## 1. 先确认“不是语法错误检测”

DRJ 插件检测的是安全/规范/可维护性规则，不是 Kotlin 编译语法检查器。

如果文件本身有语法错误，部分 inspection 可能不会触发。

## 2. 用最小样例确认插件工作

打开 `test-scenarios/MinimalVerification.kt`，确认下列两条告警是否出现：

- `KT-SEC001`（`password = "123456"`）
- `KT-SEC003`（SQL 字符串拼接）

如果最小样例能报错，说明插件本体正常。

## 3. 检查 IDE 开关

1. `Settings -> Editor -> Inspections`
2. 搜索 `Lenovo DRJ`
3. 确认 `Lenovo DRJ Security / Reliability / Maintainability / Naming / Localization` 已勾选
4. 关闭 `Power Save Mode`
5. 确认文件语言为 Kotlin

## 4. 手工触发全量检查

对 `test-scenarios` 目录执行：

- `Code -> Inspect Code...`

如果这里能看到告警但编辑器里没有，通常是实时检查开关或 profile 范围问题。

## 5. 配置文件影响

检查项目根目录是否有 `.drj.yml` 或 `.drj.yaml`，确认没有把规则设置为 `enabled: false`。

## 6. 交叉验证

使用沙箱 IDE 运行验证：

```bash
./gradlew runIde
```

若沙箱 IDE 正常，而本机 IDE 不正常，优先排查本机 IDE 的 Inspection Profile 与插件缓存。
