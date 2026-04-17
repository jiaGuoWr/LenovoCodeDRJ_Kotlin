package com.lenovo.drj.kotlin.framework.config

import com.lenovo.drj.kotlin.framework.annotation.Severity

/**
 * Root configuration class for DRJ Kotlin Analyzer.
 * Contains global settings and per-rule configurations.
 */
data class DrjConfiguration(
    /** Global settings applied to all rules */
    val global: GlobalSettings = GlobalSettings(),

    /** Per-rule configurations, keyed by rule ID */
    val rules: Map<String, RuleConfiguration> = emptyMap()
) {
    companion object {
        /** Creates a default configuration with all rules enabled */
        fun default(): DrjConfiguration {
            return DrjConfiguration()
        }

        /** Merges multiple configurations, with later ones taking precedence */
        fun merge(vararg configs: DrjConfiguration?): DrjConfiguration {
            val nonNullConfigs = configs.filterNotNull()
            if (nonNullConfigs.isEmpty()) {
                return default()
            }

            return nonNullConfigs.reduce { base, override ->
                DrjConfiguration(
                    global = base.global.merge(override.global),
                    rules = base.rules.merge(override.rules)
                )
            }
        }
    }
}

/**
 * Global settings for the plugin.
 */
data class GlobalSettings(
    /** Whether to allow Chinese characters in test files */
    val allowChineseInTestFiles: Boolean = true,

    /** Default patterns for sensitive variable names */
    val sensitiveVariablePatterns: List<String> = DEFAULT_SENSITIVE_PATTERNS,

    /** Default types that should use 'use' block */
    val closeableTypes: List<String> = DEFAULT_CLOSEABLE_TYPES,

    /** Whether to enable strict naming convention mode */
    val strictNamingConvention: Boolean = false,

    /** Whether to enable all security rules in strict mode */
    val strictSecurityMode: Boolean = false
) {
    companion object {
        val DEFAULT_SENSITIVE_PATTERNS = listOf(
            "password", "passwd", "pwd", "secret", "apikey", "api_key",
            "token", "accesstoken", "access_token", "privatekey", "private_key",
            "secretkey", "secret_key", "credential", "auth_token"
        )

        val DEFAULT_CLOSEABLE_TYPES = listOf(
            "FileInputStream", "FileOutputStream", "FileReader", "FileWriter",
            "BufferedReader", "BufferedWriter", "Socket", "Connection",
            "Statement", "PreparedStatement", "ResultSet"
        )
    }

    /**
     * Merges with another GlobalSettings, with the other taking precedence.
     */
    fun merge(other: GlobalSettings): GlobalSettings {
        return GlobalSettings(
            allowChineseInTestFiles = other.allowChineseInTestFiles.takeIf { it != allowChineseInTestFiles } ?: allowChineseInTestFiles,
            sensitiveVariablePatterns = other.sensitiveVariablePatterns.takeIf { it.isNotEmpty() } ?: sensitiveVariablePatterns,
            closeableTypes = other.closeableTypes.takeIf { it.isNotEmpty() } ?: closeableTypes,
            strictNamingConvention = other.strictNamingConvention.takeIf { it != strictNamingConvention } ?: strictNamingConvention,
            strictSecurityMode = other.strictSecurityMode.takeIf { it != strictSecurityMode } ?: strictSecurityMode
        )
    }
}

/**
 * Configuration for a specific rule.
 */
data class RuleConfiguration(
    /** Whether the rule is enabled. Null means use default. */
    val enabled: Boolean? = null,

    /** Severity level. Null means use default. */
    val severity: Severity? = null,

    /** Custom patterns for this rule (e.g., variable name patterns) */
    val customPatterns: List<String> = emptyList(),

    /** Rule-specific options */
    val options: Map<String, Any> = emptyMap()
) {
    /**
     * Checks if this rule is effectively enabled.
     * @param defaultEnabled The default enabled state from the rule definition
     */
    fun isEnabled(defaultEnabled: Boolean): Boolean {
        return enabled ?: defaultEnabled
    }

    /**
     * Gets the effective severity.
     * @param defaultSeverity The default severity from the rule definition
     */
    fun getSeverity(defaultSeverity: Severity): Severity {
        return severity ?: defaultSeverity
    }

    /**
     * Gets all patterns (default + custom).
     * @param defaultPatterns The default patterns from global settings
     */
    fun getAllPatterns(defaultPatterns: List<String>): List<String> {
        return defaultPatterns + customPatterns
    }

    /**
     * Gets a specific option value.
     */
    @Suppress("UNCHECKED_CAST")
    fun <T> getOption(key: String, defaultValue: T): T {
        return options[key] as? T ?: defaultValue
    }
}

/**
 * Extension function to merge two rule configuration maps.
 */
private fun Map<String, RuleConfiguration>.merge(
    other: Map<String, RuleConfiguration>
): Map<String, RuleConfiguration> {
    val result = this.toMutableMap()
    other.forEach { (key, value) ->
        result[key] = result[key]?.merge(value) ?: value
    }
    return result
}

/**
 * Merges with another RuleConfiguration.
 */
private fun RuleConfiguration.merge(other: RuleConfiguration): RuleConfiguration {
    return RuleConfiguration(
        enabled = other.enabled ?: enabled,
        severity = other.severity ?: severity,
        customPatterns = customPatterns + other.customPatterns,
        options = options + other.options
    )
}
