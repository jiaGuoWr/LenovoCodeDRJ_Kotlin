package com.lenovo.drj.kotlin.framework.annotation

import com.lenovo.drj.kotlin.inspections.RuleCategory

/**
 * Marks a class as a DRJ inspection rule.
 * This annotation provides metadata for automatic rule registration and documentation generation.
 *
 * Example usage:
 * ```kotlin
 * @DrjRule(
 *     id = "KT-SEC001",
 *     category = RuleCategory.SECURITY,
 *     severity = Severity.WARNING,
 *     descriptionKey = "inspection.sec001.description",
 *     tags = ["security", "secret", "hardcoded"]
 * )
 * class HardcodedSecretsInspection : AbstractDrjInspection() {
 *     // implementation
 * }
 * ```
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class DrjRule(
    /**
     * Unique rule identifier.
     * Format: KT-{CATEGORY}{NUMBER}
     * Examples: "KT-SEC001", "KT-NAME001", "KT-CHN001"
     */
    val id: String,

    /**
     * Rule category for grouping in IDE settings.
     */
    val category: RuleCategory,

    /**
     * Severity level of the rule.
     * Default: WARNING
     */
    val severity: Severity = Severity.WARNING,

    /**
     * Whether the rule is enabled by default.
     * Default: true
     */
    val enabledByDefault: Boolean = true,

    /**
     * Resource bundle key for the rule description.
     * If empty, defaults to "inspection.{shortName.lowercase()}.description"
     */
    val descriptionKey: String = "",

    /**
     * Tags for filtering and categorization.
     * Examples: ["security"], ["performance", "memory"]
     */
    val tags: Array<String> = [],

    /**
     * Resource bundle key for quick fix description.
     */
    val quickFixKey: String = "",

    /**
     * Example of non-compliant code.
     * Used for documentation generation.
     */
    val badExample: String = "",

    /**
     * Example of compliant code.
     * Used for documentation generation.
     */
    val goodExample: String = ""
)

/**
 * Severity levels for inspection rules.
 */
enum class Severity {
    ERROR,
    WARNING,
    WEAK_WARNING,
    INFORMATION
}
