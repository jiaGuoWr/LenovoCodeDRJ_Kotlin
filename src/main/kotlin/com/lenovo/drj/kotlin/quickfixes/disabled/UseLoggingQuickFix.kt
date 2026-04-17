package com.lenovo.drj.kotlin.quickfixes

import com.intellij.codeInspection.LocalQuickFix
import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.openapi.project.Project
import com.lenovo.drj.kotlin.utils.InspectionBundle
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression
import org.jetbrains.kotlin.psi.KtPsiFactory

/**
 * Quick fix to replace printStackTrace() with logging
 */
class UseLoggingQuickFix : LocalQuickFix {
    
    override fun getName(): String = InspectionBundle.message("fix.use.logging")
    
    override fun getFamilyName(): String = name
    
    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val element = descriptor.psiElement
        
        val factory = KtPsiFactory(project)
        
        when (element) {
            is KtDotQualifiedExpression -> {
                val receiver = element.receiverExpression.text
                val newExpression = factory.createExpression(
                    "logger.error(\"Exception occurred\", $receiver)"
                )
                element.replace(newExpression)
            }
            else -> {
                val comment = factory.createComment("// TODO: Replace with proper logging")
                element.parent.addBefore(comment, element)
            }
        }
    }
}
