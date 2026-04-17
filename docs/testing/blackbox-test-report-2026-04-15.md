# DRJ Plugin Black-Box Test Report (2026-04-15)

## Scope

- IDE matrix target:
  - IntelliJ IDEA 2024.2.1 equivalent line (`2024.2.6`)
  - IntelliJ IDEA 2025.x (`2025.2.6`)
  - IntelliJ IDEA 2026.1 (`2026.1`)
- Pass criteria:
  - Plugin installable and enabled
  - `Inspections` searchable for `KtSec001`, `KtSec003`, `KtName001`
  - `KT-SEC001/003/NAME001` trigger on scenario files
  - No K2 incompatibility warning
  - No `PluginException` logs for `com.lenovo.drj.kotlin`

## Artifact Preparation

- Build command:

```bash
./gradlew test check verifyPluginStructure verifyPluginProjectConfiguration buildPlugin
```

- Result: `BUILD SUCCESSFUL`
- Artifact: `build/distributions/lenovo-drj-kotlin-1.0.0.zip`
- Timestamp: `Apr 15 14:55`

## Matrix Execution

### 1) IntelliJ 2024.2 line (`platformVersion=2024.2.6`)

Command:

```bash
./gradlew cleanTest test verifyPluginProjectConfiguration verifyPluginStructure -PplatformVersion=2024.2.6
```

Result:

- Build/test pipeline passed.
- `CoreInspectionsIntegrationTest` passed (covers `KT-SEC001`, `KT-SEC003`, `KT-NAME001` trigger path).
- No `PluginException` in task output.

Status: **PASS (headless black-box path)**.

### 2) IntelliJ 2025.x (`platformVersion=2025.2.6`)

Command:

```bash
./gradlew cleanTest test verifyPluginProjectConfiguration verifyPluginStructure -PplatformVersion=2025.2.6
```

Result:

- Failed during Kotlin compile with platform metadata mismatch.
- Representative error:
  - `...ideaIC-2025.2.6... was compiled with an incompatible version of Kotlin. The binary version of its metadata is 2.2.0, expected version is 1.9.0.`

Status: **FAIL (toolchain incompatibility, Kotlin 1.9.x vs platform Kotlin 2.2 metadata)**.

### 3) IntelliJ 2026.1 (`platformVersion=2026.1`)

Commands attempted:

```bash
./gradlew cleanTest test verifyPluginProjectConfiguration verifyPluginStructure -PplatformVersion=261.23567.28
./gradlew cleanTest test verifyPluginProjectConfiguration verifyPluginStructure -PplatformVersion=2026.1
```

Result:

- Dependency resolution failed: `Could not find idea:ideaIC:261.23567.28` and `Could not find idea:ideaIC:2026.1`.
- In this environment, the 2026.1 artifact is not resolvable from configured repositories.

Status: **BLOCKED (platform artifact unavailable for automated matrix run here)**.

## K2 / Log Check

- 2024.2.6 run: no K2 incompatibility warning in task output.
- 2025.2.6 run: no explicit K2-mode warning; failure is earlier and stricter (Kotlin metadata incompatibility).
- No `PluginException` occurrences in the executed headless task outputs.

## Deployment Decision

- **Do not deploy this build to 2025.x / 2026.1 production IDEs yet.**
- Current build is only validated for 2024.2 line in this matrix.
- Required next step before deployment:
  - Upgrade plugin Kotlin toolchain to 2.x-compatible stack for 2025+/2026 platform line.
  - Re-run this matrix and then perform one manual UI validation on target IntelliJ 2026.1:
    - `Inspections` search visibility (`KtSec001/KtSec003/KtName001`)
    - scenario trigger checks in `test-scenarios/`.
