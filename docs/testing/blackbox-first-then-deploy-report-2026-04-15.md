# Black-Box Gate Report (2026-04-15)

## Environment

- Workspace: `/mnt/d/LenovoDRJ_Kotlin`
- Target IDE line: IntelliJ IDEA 2026.1 (user environment)
- Plugin artifact under test: `build/distributions/lenovo-drj-kotlin-1.0.1.zip`
- OS (build host): Linux WSL2

## Gate Checklist Results

### 1) Build and artifact gate

Command:

```bash
./gradlew test check verifyPluginStructure verifyPluginProjectConfiguration buildPlugin
```

Result: **PASS**

- `BUILD SUCCESSFUL`
- Artifact exists:
  - `build/distributions/lenovo-drj-kotlin-1.0.1.zip`

### 2) Matrix verification gate (IntelliJ IDEA + Android Studio)

#### 2024.2.6

Command:

```bash
./gradlew cleanTest test verifyPluginProjectConfiguration verifyPluginStructure -PplatformVersion=2024.2.6
```

Result: **PASS**

#### 2025.2.6

Command:

```bash
./gradlew cleanTest test verifyPluginProjectConfiguration verifyPluginStructure -PplatformVersion=2025.2.6
```

Result: **FAIL**

Key evidence:

- Repeated JVM abort in test executor.
- Root exception in logs:
  - `ClassNotFoundException: kotlinx.coroutines.debug.AgentPremain`
- Crash files generated:
  - `hs_err_pid376337.log` ... `hs_err_pid380198.log`

#### 2026.1

Commands attempted:

```bash
./gradlew verifyPluginProjectConfiguration verifyPluginStructure -PplatformVersion=261.23567.28
./gradlew verifyPluginProjectConfiguration verifyPluginStructure -PplatformVersion=IC-261.23567.28
./gradlew verifyPluginProjectConfiguration verifyPluginStructure -PplatformVersion=2026.1
./gradlew verifyPlugin
```

Result: **BLOCKED**

Key evidence:

- Cannot resolve IDE artifact from configured repositories:
  - `Could not find idea:ideaIC:261.23567.28`
  - `Could not find idea:ideaIC:2026.1`

#### Android Studio 2024.2 (local install)

Environment evidence:

- Local product info: `/home/guojia/android-studio/product-info.json`
- Product code: `AI`
- Build number: `242.23726.103.2422.13016713`

Result: **MANUAL-REQUIRED**

- In this CLI environment, Android Studio GUI plugin-install + Inspections-visibility checks are not fully automatable.
- Manual black-box run is required in local Android Studio UI using the same artifact:
  - `build/distributions/lenovo-drj-kotlin-1.0.1.zip`

### 3) Rule trigger gate (KT-SEC001 / KT-SEC003 / KT-NAME001)

Command:

```bash
./gradlew cleanTest test --tests "*CoreInspectionsIntegrationTest" -PplatformVersion=2024.2.6
```

Result: **PASS**

- Integration test suite passed for core rule triggers.

### 4) K2 and PluginException gate

Checks:

- Searched test outputs and crash logs for `PluginException` and `com.lenovo.drj.kotlin`.
- No plugin-side `PluginException` evidence found in executed headless logs.
- No explicit `K2 incompatibility` popup evidence available from CLI (UI-only), but 2026.1 compatibility remains blocked by unresolved IDE artifact in this environment.

Result: **PARTIAL (no plugin exception found, but 2026.1 UI gate unverified)**

## Deployment Decision

**Decision: NOT READY FOR DEPLOYMENT to IntelliJ IDEA 2026.1 / Android Studio yet.**

Reason:

- 2026.1 automated compatibility gate is blocked by unresolved `ideaIC` artifact in this environment.
- 2025.2.6 line shows unstable test runtime (coroutines debug agent class missing, JVM abort), indicating environment/toolchain risk not yet fully neutralized for higher IDE lines.
- Android Studio requires manual UI black-box verification (Inspections visibility + trigger checks) and is not yet marked passed.

## Next Actions

1. Stabilize test runtime for 2025.x line (remove/fix failing coroutines javaagent path in test VM startup).
2. Pin and validate a resolvable 261 build coordinate for plugin verifier in CI environment.
3. Perform one manual UI black-box run in local IntelliJ 2026.1:
   - Install `1.0.1` zip
   - Search `KtSec001/KtSec003/KtName001` in Inspections
   - Verify findings in:
     - `test-scenarios/MinimalVerification.kt`
     - `test-scenarios/ReliabilityAndNaming.kt`
   - Confirm no K2 incompatibility warning and no `PluginException` in IDE logs.
4. Perform the same manual black-box run in Android Studio `AI-242.23726.103.2422.13016713`.
