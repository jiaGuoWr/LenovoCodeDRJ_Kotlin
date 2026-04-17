# Black-Box Matrix (IntelliJ IDEA + Android Studio)

## Target Artifact

- `build/distributions/lenovo-drj-kotlin-1.0.1.zip`

## Pass Criteria

1. Plugin installs and is enabled.
2. `Inspections` can search:
   - `KtSec001`
   - `KtSec003`
   - `KtName001`
3. Rule findings trigger:
   - `KT-SEC001`, `KT-SEC003` on `test-scenarios/MinimalVerification.kt`
   - `KT-NAME001` on `test-scenarios/ReliabilityAndNaming.kt`
4. No K2 incompatibility popup.
5. No `PluginException` in IDE logs for `com.lenovo.drj.kotlin`.

## Test Matrix

| IDE | Version / Build | Scope | Status |
|---|---|---|---|
| IntelliJ IDEA Community | 2024.2.6 | Automated + Manual spot-check | Passed (automated) |
| IntelliJ IDEA Community | 2025.2.6 | Automated + Manual spot-check | Failed (runtime crash in tests) |
| IntelliJ IDEA | 2026.1 | Automated + Manual full check | Blocked (artifact resolution in this env) |
| Android Studio | AI-242.23726.103.2422.13016713 | Manual full check | Pending |

## Manual Execution Script (per IDE)

1. Uninstall old DRJ plugin.
2. `Invalidate Caches and Restart`.
3. Install `lenovo-drj-kotlin-1.0.1.zip` from disk and restart IDE.
4. Check `Inspections` search for `KtSec001`, `KtSec003`, `KtName001`.
5. Open `test-scenarios/MinimalVerification.kt`, verify `KT-SEC001`, `KT-SEC003`.
6. Open `test-scenarios/ReliabilityAndNaming.kt`, verify `KT-NAME001`.
7. If real-time highlighting misses, run `Code -> Inspect Code...` on current file.
8. Inspect IDE log for `PluginException` and `com.lenovo.drj.kotlin`.

## Result Recording Template

| IDE | Build | Install | Inspections(3/3) | Trigger(SEC001) | Trigger(SEC003) | Trigger(NAME001) | K2 Warning | PluginException | Notes |
|---|---|---|---|---|---|---|---|---|---|
| IntelliJ IDEA | 2024.2.6 |  |  |  |  |  |  |  |  |
| IntelliJ IDEA | 2025.2.6 |  |  |  |  |  |  |  |  |
| IntelliJ IDEA | 2026.1 |  |  |  |  |  |  |  |  |
| Android Studio | AI-242.23726.103.2422.13016713 |  |  |  |  |  |  |  |  |
