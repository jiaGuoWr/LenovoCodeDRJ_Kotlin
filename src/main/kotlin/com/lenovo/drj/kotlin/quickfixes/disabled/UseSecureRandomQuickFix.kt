package com.lenovo.drj.kotlin.quickfixes

import com.intellij.codeInspection.LocalQuickFix
import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.openapi.project.Project
import com.lenovo.drj.kotlin.utils.InspectionBundle
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtPsiFactory

/**
 * Quick fix to replace Random() with SecureRandom()
 */
class UseSecureRandomQuickFix : LocalQuickFix {
    
    override fun getName(): String = InspectionBundle.message("fix.use.secureRandom")
    
    override fun getFamilyName(): String = name
    
    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val element = descriptor.psiElement
        val callExpression = element as? KtCallExpression ?: return
        
        val factory = KtPsiFactory(project)
        val newExpression = factory.createExpression("java.security.SecureRandom()")
        
        callExpression.replace(newExpression)
    }
}
