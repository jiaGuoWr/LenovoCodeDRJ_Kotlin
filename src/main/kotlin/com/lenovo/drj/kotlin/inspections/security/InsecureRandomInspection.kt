package com.lenovo.drj.kotlin.inspections.security

import com.intellij.codeInspection.ProblemsHolder
import com.lenovo.drj.kotlin.framework.annotation.DrjRule
import com.lenovo.drj.kotlin.framework.annotation.Severity
import com.lenovo.drj.kotlin.inspections.AbstractDrjInspection
import com.lenovo.drj.kotlin.inspections.RuleCategory
import com.lenovo.drj.kotlin.quickfixes.UseSecureRandomQuickFix
import com.lenovo.drj.kotlin.utils.InspectionBundle
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtProperty
import org.jetbrains.kotlin.psi.KtVisitorVoid

/**
 * KT-SEC005: Detects insecure random number generator usage.
 *
 * Use SecureRandom for security-sensitive operations.
 */
@DrjRule(
    id = "KT-SEC005",
    category = RuleCategory.SECURITY,
    severity = Severity.WARNING,
    enabledByDefault = true,
    descriptionKey = "inspection.sec005.description",
    tags = ["security", "random", "securerandom", "cryptography"],
    badExample = """
        val random = Random()
        val token = random.nextInt()  // Not cryptographically secure!
    """,
    goodExample = """
        val secureRandom = SecureRandom()
        val token = secureRandom.nextInt()  // Cryptographically secure
    """
)
class InsecureRandomInspection : AbstractDrjInspection() {

    private val securitySensitiveContexts = setOf(
        "token", "key", "secret", "password", "salt", "nonce",
        "iv", "session", "auth", "crypto", "encrypt", "hash"
    )
    
    override fun createVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): KtVisitorVoid {
        return object : KtVisitorVoid() {
            override fun visitCallExpression(expression: KtCallExpression) {
                super.visitCallExpression(expression)
                checkRandomUsage(expression, holder)
            }
            
            override fun visitProperty(property: KtProperty) {
                super.visitProperty(property)
                checkPropertyWithRandom(property, holder)
            }
        }
    }
    
    private fun checkRandomUsage(expression: KtCallExpression, holder: ProblemsHolder) {
        val callee = expression.calleeExpression?.text ?: return
        
        if (callee == "Random" || callee == "kotlin.random.Random") {
            if (isInSecuritySensitiveContext(expression)) {
                holder.registerProblem(
                    expression,
                    prefixedMessage(InspectionBundle.message("inspection.sec005.message")),
                    UseSecureRandomQuickFix()
                )
            }
        }
    }
    
    private fun checkPropertyWithRandom(property: KtProperty, holder: ProblemsHolder) {
        val name = property.name?.lowercase() ?: return
        val initializer = property.initializer
        
        if (initializer is KtCallExpression) {
            val callee = initializer.calleeExpression?.text
            if (callee == "Random" || callee == "kotlin.random.Random") {
                if (securitySensitiveContexts.any { name.contains(it) }) {
                    holder.registerProblem(
                        initializer,
                        prefixedMessage(InspectionBundle.message("inspection.sec005.message")),
                        UseSecureRandomQuickFix()
                    )
                }
            }
        }
    }
    
    private fun isInSecuritySensitiveContext(expression: KtCallExpression): Boolean {
        var parent = expression.parent
        while (parent != null) {
            val text = parent.text.lowercase()
            if (securitySensitiveContexts.any { text.contains(it) }) {
                return true
            }
            parent = parent.parent
        }
        return false
    }
}
