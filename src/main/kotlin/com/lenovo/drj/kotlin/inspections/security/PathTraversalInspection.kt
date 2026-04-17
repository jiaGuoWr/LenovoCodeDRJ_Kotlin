package com.lenovo.drj.kotlin.inspections.security

import com.intellij.codeInspection.ProblemsHolder
import com.lenovo.drj.kotlin.framework.annotation.DrjRule
import com.lenovo.drj.kotlin.framework.annotation.Severity
import com.lenovo.drj.kotlin.inspections.AbstractDrjInspection
import com.lenovo.drj.kotlin.inspections.RuleCategory
import com.lenovo.drj.kotlin.utils.InspectionBundle
import org.jetbrains.kotlin.psi.*

/**
 * KT-SEC002: Detects path traversal risks.
 *
 * Validate and normalize paths to prevent directory traversal attacks.
 */
@DrjRule(
    id = "KT-SEC002",
    category = RuleCategory.SECURITY,
    severity = Severity.WARNING,
    enabledByDefault = true,
    descriptionKey = "inspection.sec002.description",
    tags = ["security", "path-traversal", "file-system", "input-validation"],
    badExample = """
        val file = File(userInput)  // Dangerous: user can input "../../etc/passwd"
    """,
    goodExample = """
        val safePath = Paths.get(baseDir).resolve(userInput).normalize()
        if (!safePath.startsWith(baseDir)) throw SecurityException()
        val file = safePath.toFile()
    """
)
class PathTraversalInspection : AbstractDrjInspection() {

    private val fileConstructorTypes = setOf(
        "File", "FileInputStream", "FileOutputStream", "FileReader", "FileWriter",
        "RandomAccessFile", "Path", "Paths"
    )

    private val pathMethods = setOf(
        "resolve", "resolveSibling", "get"
    )
    
    override fun createVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): KtVisitorVoid {
        return object : KtVisitorVoid() {
            override fun visitCallExpression(expression: KtCallExpression) {
                super.visitCallExpression(expression)
                checkCallExpression(expression, holder)
            }
            
            override fun visitBinaryExpression(expression: KtBinaryExpression) {
                super.visitBinaryExpression(expression)
                checkBinaryExpression(expression, holder)
            }
        }
    }
    
    private fun checkCallExpression(expression: KtCallExpression, holder: ProblemsHolder) {
        val callee = expression.calleeExpression?.text ?: return
        
        if (callee in fileConstructorTypes || callee in pathMethods) {
            val args = expression.valueArguments
            for (arg in args) {
                val argExpr = arg.getArgumentExpression()
                if (isUserInputExpression(argExpr)) {
                    holder.registerProblem(
                        expression,
                        prefixedMessage(InspectionBundle.message("inspection.sec002.message"))
                    )
                    return
                }
            }
        }
    }
    
    private fun checkBinaryExpression(expression: KtBinaryExpression, holder: ProblemsHolder) {
        if (expression.operationToken.toString() != "PLUS") return
        
        val parent = expression.parent
        if (parent is KtCallExpression) {
            val callee = parent.calleeExpression?.text
            if (callee in fileConstructorTypes) {
                if (hasUserInputInBinaryExpression(expression)) {
                    holder.registerProblem(
                        expression,
                        prefixedMessage(InspectionBundle.message("inspection.sec002.message"))
                    )
                }
            }
        }
    }
    
    private fun isUserInputExpression(expression: KtExpression?): Boolean {
        if (expression == null) return false
        
        return when (expression) {
            is KtNameReferenceExpression -> {
                val name = expression.getReferencedName().lowercase()
                name.contains("input") || name.contains("param") || 
                name.contains("request") || name.contains("user") ||
                name.contains("path") || name.contains("filename")
            }
            is KtDotQualifiedExpression -> {
                val text = expression.text.lowercase()
                text.contains("getparameter") || text.contains("readln") ||
                text.contains("input") || text.contains("args")
            }
            is KtBinaryExpression -> {
                isUserInputExpression(expression.left) || isUserInputExpression(expression.right)
            }
            is KtStringTemplateExpression -> {
                expression.entries.any { it is KtStringTemplateEntryWithExpression }
            }
            else -> false
        }
    }
    
    private fun hasUserInputInBinaryExpression(expression: KtBinaryExpression): Boolean {
        return isUserInputExpression(expression.left) || isUserInputExpression(expression.right)
    }
}
