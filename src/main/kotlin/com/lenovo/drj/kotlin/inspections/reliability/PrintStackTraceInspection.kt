package com.lenovo.drj.kotlin.inspections.reliability

import com.intellij.codeInspection.ProblemsHolder
import com.lenovo.drj.kotlin.framework.annotation.DrjRule
import com.lenovo.drj.kotlin.framework.annotation.Severity
import com.lenovo.drj.kotlin.inspections.AbstractDrjInspection
import com.lenovo.drj.kotlin.inspections.RuleCategory
import com.lenovo.drj.kotlin.quickfixes.UseLoggingQuickFix
import com.lenovo.drj.kotlin.utils.InspectionBundle
import com.lenovo.drj.kotlin.utils.PsiUtils
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression
import org.jetbrains.kotlin.psi.KtVisitorVoid

/**
 * KT-EXC001: Detects printStackTrace() usage.
 *
 * Avoid using printStackTrace(), use proper logging instead.
 * Printing full stack traces may expose internal system structure.
 */
@DrjRule(
    id = "KT-EXC001",
    category = RuleCategory.RELIABILITY,
    severity = Severity.WARNING,
    enabledByDefault = true,
    descriptionKey = "inspection.exc001.description",
    tags = ["reliability", "logging", "exception-handling", "security"],
    badExample = """
        try {
            riskyOperation()
        } catch (e: Exception) {
            e.printStackTrace()  // Bad: exposes internal info
        }
    """,
    goodExample = """
        try {
            riskyOperation()
        } catch (e: Exception) {
            logger.error("Operation failed", e)  // Good: proper logging
        }
    """
)
class PrintStackTraceInspection : AbstractDrjInspection() {

    private val problematicMethods = setOf(
        "printStackTrace",
        "stackTrace"
    )
    
    override fun createVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): KtVisitorVoid {
        return object : KtVisitorVoid() {
            override fun visitCallExpression(expression: KtCallExpression) {
                super.visitCallExpression(expression)
                checkPrintStackTrace(expression, holder)
            }
            
            override fun visitDotQualifiedExpression(expression: KtDotQualifiedExpression) {
                super.visitDotQualifiedExpression(expression)
                checkDotQualifiedExpression(expression, holder)
            }
        }
    }
    
    private fun checkPrintStackTrace(expression: KtCallExpression, holder: ProblemsHolder) {
        val callee = expression.calleeExpression?.text ?: return
        
        if (callee == "printStackTrace") {
            if (PsiUtils.isInsideCatchBlock(expression)) {
                holder.registerProblem(
                    expression,
                    prefixedMessage(InspectionBundle.message("inspection.exc001.message")),
                    UseLoggingQuickFix()
                )
            }
        }
    }
    
    private fun checkDotQualifiedExpression(expression: KtDotQualifiedExpression, holder: ProblemsHolder) {
        val selector = expression.selectorExpression
        
        if (selector is KtCallExpression) {
            val methodName = selector.calleeExpression?.text
            
            if (methodName == "printStackTrace") {
                holder.registerProblem(
                    expression,
                    prefixedMessage(InspectionBundle.message("inspection.exc001.message")),
                    UseLoggingQuickFix()
                )
            }
        }
        
        val selectorText = selector?.text
        if (selectorText == "stackTrace" || selectorText == "stackTraceToString()") {
            val parent = expression.parent
            if (parent is KtCallExpression) {
                val parentCallee = parent.calleeExpression?.text
                if (parentCallee == "println" || parentCallee == "print") {
                    holder.registerProblem(
                        parent,
                        prefixedMessage(InspectionBundle.message("inspection.exc001.message")),
                        UseLoggingQuickFix()
                    )
                }
            }
            
            if (parent is KtDotQualifiedExpression) {
                val grandSelector = parent.selectorExpression
                if (grandSelector is KtCallExpression) {
                    val grandMethodName = grandSelector.calleeExpression?.text
                    if (grandMethodName == "println" || grandMethodName == "print") {
                        holder.registerProblem(
                            parent,
                            prefixedMessage(InspectionBundle.message("inspection.exc001.message")),
                            UseLoggingQuickFix()
                        )
                    }
                }
            }
        }
    }
}
