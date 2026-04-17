package com.lenovo.drj.kotlin.inspections.security

import com.intellij.codeInspection.ProblemsHolder
import com.lenovo.drj.kotlin.framework.annotation.DrjRule
import com.lenovo.drj.kotlin.framework.annotation.Severity
import com.lenovo.drj.kotlin.inspections.AbstractDrjInspection
import com.lenovo.drj.kotlin.inspections.RuleCategory
import com.lenovo.drj.kotlin.utils.InspectionBundle
import com.lenovo.drj.kotlin.utils.PatternUtils
import com.lenovo.drj.kotlin.utils.PsiUtils
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression
import org.jetbrains.kotlin.psi.KtStringTemplateExpression
import org.jetbrains.kotlin.psi.KtVisitorVoid

/**
 * KT-SEC006: Detects Regex DoS (ReDoS) risks.
 *
 * Complex regex patterns may cause denial-of-service attacks through
 * catastrophic backtracking.
 */
@DrjRule(
    id = "KT-SEC006",
    category = RuleCategory.SECURITY,
    severity = Severity.WARNING,
    enabledByDefault = true,
    descriptionKey = "inspection.sec006.description",
    tags = ["security", "redos", "regex", "denial-of-service"],
    badExample = """
        // Dangerous: nested quantifiers with overlapping patterns
        val regex = "(a+)+\$".toRegex()
        regex.matches("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaa!")
    """,
    goodExample = """
        // Safe: limit input size before regex matching
        if (input.length > 1000) throw IllegalArgumentException()
        val regex = "^[a-zA-Z]+\$".toRegex()
    """
)
class RegexDosInspection : AbstractDrjInspection() {

    private val regexConstructors = setOf(
        "Regex", "Pattern", "toRegex"
    )
    
    override fun createVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): KtVisitorVoid {
        return object : KtVisitorVoid() {
            override fun visitCallExpression(expression: KtCallExpression) {
                super.visitCallExpression(expression)
                checkRegexPattern(expression, holder)
            }
        }
    }
    
    private fun checkRegexPattern(expression: KtCallExpression, holder: ProblemsHolder) {
        val callee = expression.calleeExpression?.text ?: return

        if (callee !in regexConstructors) return

        val patternExpr: KtStringTemplateExpression? = if (callee == "toRegex") {
            val dotExpr = expression.parent as? KtDotQualifiedExpression
            dotExpr?.receiverExpression as? KtStringTemplateExpression
        } else {
            val args = expression.valueArguments
            if (args.isEmpty()) return
            args[0].getArgumentExpression() as? KtStringTemplateExpression
        }

        if (patternExpr != null) {
            val pattern = PsiUtils.run { patternExpr.plainContent }
            if (PatternUtils.isDangerousRegex(pattern)) {
                val reportElement = if (callee == "toRegex") expression.parent ?: expression else expression
                holder.registerProblem(
                    reportElement,
                    prefixedMessage(InspectionBundle.message("inspection.sec006.message"))
                )
            }
        }
    }
}
