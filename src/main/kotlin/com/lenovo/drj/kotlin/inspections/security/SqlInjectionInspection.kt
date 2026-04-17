package com.lenovo.drj.kotlin.inspections.security

import com.intellij.codeInspection.ProblemsHolder
import com.lenovo.drj.kotlin.framework.annotation.DrjRule
import com.lenovo.drj.kotlin.framework.annotation.Severity
import com.lenovo.drj.kotlin.inspections.AbstractDrjInspection
import com.lenovo.drj.kotlin.inspections.RuleCategory
import com.lenovo.drj.kotlin.utils.InspectionBundle
import com.lenovo.drj.kotlin.utils.PatternUtils
import com.lenovo.drj.kotlin.utils.PsiUtils
import org.jetbrains.kotlin.psi.*

/**
 * KT-SEC003: Detects SQL injection risks.
 *
 * Use parameterized queries to prevent SQL injection.
 */
@DrjRule(
    id = "KT-SEC003",
    category = RuleCategory.SECURITY,
    severity = Severity.ERROR,
    enabledByDefault = true,
    descriptionKey = "inspection.sec003.description",
    tags = ["security", "sql-injection", "database", "input-validation"]
)
class SqlInjectionInspection : AbstractDrjInspection() {

    private val sqlExecutionMethods = setOf(
        "executeQuery", "executeUpdate", "execute", "prepareStatement",
        "createStatement", "rawQuery", "execSQL"
    )

    override fun createVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): KtVisitorVoid {
        return object : KtVisitorVoid() {
            override fun visitCallExpression(expression: KtCallExpression) {
                super.visitCallExpression(expression)
                checkSqlCall(expression, holder)
            }

            override fun visitBinaryExpression(expression: KtBinaryExpression) {
                super.visitBinaryExpression(expression)
                checkStringConcatenation(expression, holder)
            }
        }
    }

    private fun checkSqlCall(expression: KtCallExpression, holder: ProblemsHolder) {
        val dotExpr = expression.parent as? KtDotQualifiedExpression ?: return
        val methodName = expression.calleeExpression?.text ?: return

        if (methodName !in sqlExecutionMethods) return

        val args = expression.valueArguments
        if (args.isEmpty()) return

        val firstArg = args[0].getArgumentExpression()
        if (isSqlWithConcatenation(firstArg)) {
            holder.registerProblem(
                expression,
                prefixedMessage(InspectionBundle.message("inspection.sec003.message"))
            )
        }
    }

    private fun checkStringConcatenation(expression: KtBinaryExpression, holder: ProblemsHolder) {
        if (expression.operationToken.toString() != "PLUS") return

        val left = expression.left
        val right = expression.right

        val leftText = extractStringContent(left)
        val rightText = extractStringContent(right)

        val combinedText = (leftText ?: "") + (rightText ?: "")

        if (PatternUtils.looksLikeSql(combinedText)) {
            if (hasVariableInConcatenation(expression)) {
                val parent = findParentCall(expression)
                if (parent != null) {
                    val methodName = parent.calleeExpression?.text
                    if (methodName in sqlExecutionMethods) {
                        holder.registerProblem(
                            expression,
                            prefixedMessage(InspectionBundle.message("inspection.sec003.message"))
                        )
                    }
                }
            }
        }
    }

    private fun isSqlWithConcatenation(expression: KtExpression?): Boolean {
        if (expression == null) return false

        return when (expression) {
            is KtStringTemplateExpression -> {
                val content = PsiUtils.run { expression.plainContent }
                PatternUtils.looksLikeSql(content) && expression.entries.any {
                    it is KtStringTemplateEntryWithExpression
                }
            }
            is KtBinaryExpression -> {
                if (expression.operationToken.toString() == "PLUS") {
                    val leftText = extractStringContent(expression.left)
                    val rightText = extractStringContent(expression.right)
                    val combined = (leftText ?: "") + (rightText ?: "")
                    PatternUtils.looksLikeSql(combined) && hasVariableInConcatenation(expression)
                } else false
            }
            else -> false
        }
    }

    private fun extractStringContent(expression: KtExpression?): String? {
        if (expression == null) return null
        return when (expression) {
            is KtStringTemplateExpression -> PsiUtils.run { expression.plainContent }
            is KtBinaryExpression -> {
                val left = extractStringContent(expression.left)
                val right = extractStringContent(expression.right)
                (left ?: "") + (right ?: "")
            }
            else -> null
        }
    }

    private fun hasVariableInConcatenation(expression: KtBinaryExpression): Boolean {
        val left = expression.left
        val right = expression.right

        return isVariableReference(left) || isVariableReference(right) ||
               (left is KtBinaryExpression && hasVariableInConcatenation(left)) ||
               (right is KtBinaryExpression && hasVariableInConcatenation(right))
    }

    private fun isVariableReference(expression: KtExpression?): Boolean {
        return when (expression) {
            is KtNameReferenceExpression -> true
            is KtDotQualifiedExpression -> true
            is KtCallExpression -> true
            else -> false
        }
    }

    private fun findParentCall(expression: KtExpression): KtCallExpression? {
        var parent = expression.parent
        while (parent != null) {
            if (parent is KtCallExpression) return parent
            if (parent is KtValueArgument) {
                val argList = parent.parent as? KtValueArgumentList
                return argList?.parent as? KtCallExpression
            }
            parent = parent.parent
        }
        return null
    }
}
