package com.lenovo.drj.kotlin.inspections.security

import com.intellij.codeInspection.ProblemsHolder
import com.lenovo.drj.kotlin.framework.annotation.DrjRule
import com.lenovo.drj.kotlin.framework.annotation.Severity
import com.lenovo.drj.kotlin.inspections.AbstractDrjInspection
import com.lenovo.drj.kotlin.inspections.RuleCategory
import com.lenovo.drj.kotlin.utils.InspectionBundle
import com.lenovo.drj.kotlin.utils.PsiUtils
import org.jetbrains.kotlin.psi.KtProperty
import org.jetbrains.kotlin.psi.KtStringTemplateExpression
import org.jetbrains.kotlin.psi.KtVisitorVoid

/**
 * KT-SEC001: Detects hardcoded sensitive information.
 *
 * Sensitive information like passwords and API keys should not be hardcoded.
 */
@DrjRule(
    id = "KT-SEC001",
    category = RuleCategory.SECURITY,
    severity = Severity.WARNING,
    enabledByDefault = true,
    descriptionKey = "inspection.sec001.description",
    tags = ["security", "secret", "hardcoded", "password", "api-key"],
    badExample = """
        val password = "MySecretPassword123"
        val apiKey = "sk-1234567890abcdef"
    """,
    goodExample = """
        val password = System.getenv("DB_PASSWORD")
        val apiKey = BuildConfig.API_KEY
    """
)
class HardcodedSecretsInspection : AbstractDrjInspection() {
    
    override fun createVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): KtVisitorVoid {
        val context = runtimeContext(holder)
        val configuredPatterns = (
            context.globalSettings.sensitiveVariablePatterns + context.ruleConfiguration.customPatterns
        ).map { it.lowercase() }

        return object : KtVisitorVoid() {
            override fun visitProperty(property: KtProperty) {
                super.visitProperty(property)
                checkProperty(property, holder, configuredPatterns)
            }
        }
    }
    
    private fun checkProperty(property: KtProperty, holder: ProblemsHolder, configuredPatterns: List<String>) {
        val name = property.name ?: return

        if (!isSensitiveVariableName(name, configuredPatterns)) return

        val initializer = property.initializer
        if (initializer is KtStringTemplateExpression) {
            if (PsiUtils.isHardcodedString(initializer)) {
                val content = PsiUtils.run { initializer.plainContent }
                if (content.isNotBlank() && !isPlaceholderValue(content)) {
                    holder.registerProblem(
                        property.nameIdentifier ?: property,
                        prefixedMessage(InspectionBundle.message("inspection.sec001.message", name))
                    )
                }
            }
        }
    }
    
    private fun isPlaceholderValue(value: String): Boolean {
        val placeholders = listOf(
            "", "null", "none", "empty", "placeholder", "xxx", "todo",
            "your_password_here", "your_api_key_here", "change_me"
        )
        return placeholders.any { value.equals(it, ignoreCase = true) }
    }

    private fun isSensitiveVariableName(name: String, configuredPatterns: List<String>): Boolean {
        val lowerName = name.lowercase()
        return configuredPatterns.any { pattern -> lowerName.contains(pattern) }
    }
}
