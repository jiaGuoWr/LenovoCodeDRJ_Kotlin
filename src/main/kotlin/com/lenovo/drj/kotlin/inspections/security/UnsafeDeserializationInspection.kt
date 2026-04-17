package com.lenovo.drj.kotlin.inspections.security

import com.intellij.codeInspection.ProblemsHolder
import com.lenovo.drj.kotlin.framework.annotation.DrjRule
import com.lenovo.drj.kotlin.framework.annotation.Severity
import com.lenovo.drj.kotlin.inspections.AbstractDrjInspection
import com.lenovo.drj.kotlin.inspections.RuleCategory
import com.lenovo.drj.kotlin.utils.InspectionBundle
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression
import org.jetbrains.kotlin.psi.KtVisitorVoid

/**
 * KT-SEC004: Detects unsafe deserialization.
 *
 * ObjectInputStream deserialization poses remote code execution risks.
 */
@DrjRule(
    id = "KT-SEC004",
    category = RuleCategory.SECURITY,
    severity = Severity.ERROR,
    enabledByDefault = true,
    descriptionKey = "inspection.sec004.description",
    tags = ["security", "deserialization", "rce", "objectinputstream"],
    badExample = """
        val ois = ObjectInputStream(inputStream)
        val obj = ois.readObject()  // Dangerous!
    """,
    goodExample = """
        // Use JSON serialization instead
        val mapper = ObjectMapper()
        val obj = mapper.readValue(json, MyClass::class.java)
    """
)
class UnsafeDeserializationInspection : AbstractDrjInspection() {

    private val unsafeDeserializationTypes = setOf(
        "ObjectInputStream",
        "XMLDecoder",
        "XStream"
    )

    private val unsafeDeserializationMethods = setOf(
        "readObject",
        "readUnshared"
    )
    
    override fun createVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): KtVisitorVoid {
        return object : KtVisitorVoid() {
            override fun visitCallExpression(expression: KtCallExpression) {
                super.visitCallExpression(expression)
                checkForUnsafeDeserialization(expression, holder)
            }
        }
    }
    
    private fun checkForUnsafeDeserialization(expression: KtCallExpression, holder: ProblemsHolder) {
        val callee = expression.calleeExpression?.text ?: return
        
        if (callee in unsafeDeserializationTypes) {
            holder.registerProblem(
                expression,
                prefixedMessage(InspectionBundle.message("inspection.sec004.message"))
            )
            return
        }
        
        if (callee in unsafeDeserializationMethods) {
            val dotExpr = expression.parent as? KtDotQualifiedExpression
            if (dotExpr != null) {
                val receiverText = dotExpr.receiverExpression.text
                if (unsafeDeserializationTypes.any { receiverText.contains(it) }) {
                    holder.registerProblem(
                        expression,
                        prefixedMessage(InspectionBundle.message("inspection.sec004.message"))
                    )
                }
            }
        }
    }
}
