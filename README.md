# Lenovo DRJ Kotlin Analyzer

A comprehensive Kotlin code analyzer plugin for IntelliJ IDEA and Android Studio. This plugin provides static analysis similar to Roslyn for C#.

## Architecture Highlights

- **Annotation-Driven Registration**: Define rules using `@DrjRule` annotation
- **YAML Configuration**: Project-level `.drj.yml` configuration support
- **Auto-Generated Documentation**: Rule documentation generated from annotations
- **Quick Fixes**: Automatic code corrections with Alt+Enter

## Features

### Localization Rules
- **KT-CHN001**: Detects Chinese characters in comments (for international team collaboration)

### Security Rules
- **KT-SEC001**: Hardcoded sensitive information (passwords, API keys, tokens)
- **KT-SEC002**: Path traversal risk detection
- **KT-SEC003**: SQL injection risk detection
- **KT-SEC004**: Unsafe deserialization (ObjectInputStream)
- **KT-SEC005**: Insecure random number generator (Random vs SecureRandom)
- **KT-SEC006**: Regex DoS (ReDoS) risk detection
- **KT-SEC007**: Resource leak detection (missing `use` block)

### Reliability Rules
- **KT-EXC001**: `printStackTrace()` usage detection

### Maintainability Rules
- **KT-CODE001**: Commented-out code detection

### Naming Rules
- **KT-NAME001**: Kotlin naming convention enforcement (PascalCase, camelCase, SCREAMING_SNAKE_CASE)

## Installation

### From Source

1. Clone the repository
2. Open the project in IntelliJ IDEA
3. Run `./gradlew buildPlugin`
4. Install the plugin from `build/distributions/`

### From JetBrains Marketplace

1. Open **Settings/Preferences > Plugins > Marketplace**
2. Search for **"Lenovo DRJ Kotlin Analyzer"**
3. Click **Install** and restart the IDE

Or visit: https://plugins.jetbrains.com/plugin/com.lenovo.drj.kotlin

## Quick Start

### Option 1: Run in Sandbox IDE (Recommended for Testing)

```bash
# Interactive menu for testing
./run-test.sh        # Linux/macOS
run-test.bat         # Windows

# Or directly run sandbox IDE
./gradlew runIde
```

The sandbox IDE will open with the plugin pre-installed. Open the `test-scenarios/` folder to see violations highlighted.

### Option 2: Install to Your IDE

```bash
# Build the plugin
./gradlew buildPlugin

# Install the generated ZIP from:
# build/distributions/lenovo-drj-kotlin-analyzer-*.zip
```

## Building

```bash
# Build the plugin
./gradlew buildPlugin

# Run tests
./gradlew test

# Run the plugin in a sandbox IDE
./gradlew runIde

# Verify plugin compatibility
./gradlew verifyPlugin
```

See [DEPLOYMENT_GUIDE.md](DEPLOYMENT_GUIDE.md) for detailed deployment instructions.

## Configuration

### IDE Settings

Go to **Settings/Preferences > Tools > DRJ Kotlin Analyzer** to configure:

- Sensitive variable patterns
- Closeable types to check
- Allow Chinese in test files
- Strict naming convention mode

### Project Configuration File (.drj.yml)

Create `.drj.yml` in your project root:

```yaml
version: "1.0"

rules:
  # Disable Chinese in comments check
  KT-CHN001:
    enabled: false

  # Elevate hardcoded secrets to ERROR level
  KT-SEC001:
    severity: error
    customPatterns:
      - "apiSecret"
      - "privateToken"

  # Strict naming convention
  KT-NAME001:
    options:
      strictMode: true
```

See [.drj.example.yml](.drj.example.yml) for full example.

## Configuration

Go to **Settings/Preferences > Tools > DRJ Kotlin Analyzer** to configure:

- Sensitive variable patterns
- Closeable types to check
- Allow Chinese in test files
- Strict naming convention mode

## Rule Examples

### KT-SEC001 - Hardcoded Secrets
```kotlin
// ❌ Triggers KT-SEC001
val password = "MySecretPassword123"
val apiKey = "sk-1234567890abcdef"

// ✅ Correct
val password = System.getenv("DB_PASSWORD")
val apiKey = BuildConfig.API_KEY
```

### KT-SEC003 - SQL Injection
```kotlin
// ❌ Triggers KT-SEC003
val query = "SELECT * FROM users WHERE name = '$userName'"

// ✅ Correct
val query = "SELECT * FROM users WHERE name = ?"
statement.setString(1, userName)
```

### KT-SEC007 - Resource Leak
```kotlin
// ❌ Triggers KT-SEC007
val stream = FileInputStream(file)
stream.read()

// ✅ Correct
FileInputStream(file).use { stream ->
    stream.read()
}
```

### KT-EXC001 - printStackTrace
```kotlin
// ❌ Triggers KT-EXC001
catch (e: Exception) {
    e.printStackTrace()
}

// ✅ Correct
catch (e: Exception) {
    logger.error("Operation failed", e)
}
```

### KT-NAME001 - Naming Convention
```kotlin
// ❌ Triggers KT-NAME001
class user_service { }
fun GetUserData() { }
const val maxSize = 100

// ✅ Correct
class UserService { }
fun getUserData() { }
const val MAX_SIZE = 100
```

## Compatibility

- IntelliJ IDEA 2023.3+
- Android Studio Iguana+

## License

Copyright (c) Lenovo. All rights reserved.
