package com.lenovo.drj.kotlin.inspections.security

import com.intellij.codeInspection.ProblemsHolder
import com.lenovo.drj.kotlin.framework.annotation.DrjRule
import com.lenovo.drj.kotlin.framework.annotation.Severity
import com.lenovo.drj.kotlin.inspections.AbstractDrjInspection
import com.lenovo.drj.kotlin.inspections.RuleCategory
import com.lenovo.drj.kotlin.quickfixes.WrapWithUseQuickFix
import com.lenovo.drj.kotlin.utils.InspectionBundle
import com.lenovo.drj.kotlin.utils.PsiUtils
import org.jetbrains.kotlin.psi.*

/**
 * KT-SEC007: Detects resource leaks.
 *
 * Use 'use' block to ensure proper resource disposal.
 */
@DrjRule(
    id = "KT-SEC007",
    category = RuleCategory.SECURITY,
    severity = Severity.WARNING,
    enabledByDefault = true,
    descriptionKey = "inspection.sec007.description",
    tags = ["security", "resource-leak", "memory", "streams"],
    badExample = """
        val stream = FileInputStream(file)
        stream.read()  // Resource may not be closed!
    """,
    goodExample = """
        FileInputStream(file).use { stream ->
            stream.read()  // Automatically closed
        }
    """
)
class ResourceLeakInspection : AbstractDrjInspection() {
    
    override fun createVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): KtVisitorVoid {
        val context = runtimeContext(holder)
        val closeableTypes = (
            context.globalSettings.closeableTypes + context.ruleConfiguration.customPatterns
        ).toSet()

        return object : KtVisitorVoid() {
            override fun visitProperty(property: KtProperty) {
                super.visitProperty(property)
                checkPropertyForResourceLeak(property, holder, closeableTypes)
            }
            
            override fun visitCallExpression(expression: KtCallExpression) {
                super.visitCallExpression(expression)
                checkCallExpressionForResourceLeak(expression, holder, closeableTypes)
            }
        }
    }
    
    private fun checkPropertyForResourceLeak(property: KtProperty, holder: ProblemsHolder, closeableTypes: Set<String>) {
        val initializer = property.initializer ?: return
        
        if (initializer is KtCallExpression) {
            val callee = initializer.calleeExpression?.text ?: return
            
            if (callee in closeableTypes) {
                if (!isProperlyManaged(property)) {
                    holder.registerProblem(
                        property.nameIdentifier ?: property,
                        prefixedMessage(InspectionBundle.message("inspection.sec007.message", property.name ?: "resource")),
                        WrapWithUseQuickFix()
                    )
                }
            }
        }
    }
    
    private fun checkCallExpressionForResourceLeak(expression: KtCallExpression, holder: ProblemsHolder, closeableTypes: Set<String>) {
        val callee = expression.calleeExpression?.text ?: return
        
        if (callee !in closeableTypes) return
        
        if (PsiUtils.isInsideUseBlock(expression)) return
        
        val parent = expression.parent
        when (parent) {
            is KtProperty -> return
            is KtDotQualifiedExpression -> {
                val selector = parent.selectorExpression
                if (selector is KtCallExpression) {
                    val selectorName = selector.calleeExpression?.text
                    if (selectorName == "use" || selectorName == "useLines" || selectorName == "buffered") {
                        return
                    }
                }
            }
            is KtValueArgument -> return
            is KtReturnExpression -> return
        }
    }
    
    private fun isProperlyManaged(property: KtProperty): Boolean {
        if (PsiUtils.isInsideUseBlock(property)) {
            return true
        }
        
        val containingBlock = property.parent as? KtBlockExpression ?: return false
        val statements = containingBlock.statements
        val propertyIndex = statements.indexOf(property)
        
        for (i in propertyIndex + 1 until statements.size) {
            val statement = statements[i]
            if (statement is KtTryExpression) {
                val finallyBlock = statement.finallyBlock
                if (finallyBlock != null) {
                    val finallyText = finallyBlock.text
                    if (finallyText.contains("close()") && 
                        finallyText.contains(property.name ?: "")) {
                        return true
                    }
                }
            }
            
            if (statement is KtDotQualifiedExpression) {
                val receiver = statement.receiverExpression.text
                val selector = statement.selectorExpression
                if (receiver == property.name && selector is KtCallExpression) {
                    if (selector.calleeExpression?.text == "use") {
                        return true
                    }
                }
            }
        }
        
        return false
    }
}
