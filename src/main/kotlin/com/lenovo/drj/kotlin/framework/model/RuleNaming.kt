package com.lenovo.drj.kotlin.framework.model

/**
 * Canonical naming rules for rule id/short name/resource keys.
 * This is the single source of truth used by inspections, tests, and validation tooling.
 */
object RuleNaming {
    private val idPattern = Regex("^KT-([A-Z]+)(\\d+)$")

    fun validateRuleId(ruleId: String) {
        require(idPattern.matches(ruleId)) {
            "Invalid rule id '$ruleId'. Expected format: KT-<CATEGORY><NUMBER>, e.g. KT-SEC001"
        }
    }

    fun shortName(ruleId: String): String {
        val match = idPattern.matchEntire(ruleId)
            ?: throw IllegalArgumentException("Invalid rule id '$ruleId'")
        val category = match.groupValues[1]
        val number = match.groupValues[2]
        val categoryWord = category.lowercase().replaceFirstChar { it.uppercase() }
        return "Kt$categoryWord$number"
    }

    fun keySuffix(ruleId: String): String {
        val match = idPattern.matchEntire(ruleId)
            ?: throw IllegalArgumentException("Invalid rule id '$ruleId'")
        return match.groupValues[1].lowercase() + match.groupValues[2]
    }

    fun displayNameKey(ruleId: String): String = "inspection.${keySuffix(ruleId)}.name"

    fun descriptionKey(ruleId: String): String = "inspection.${keySuffix(ruleId)}.description"
}
