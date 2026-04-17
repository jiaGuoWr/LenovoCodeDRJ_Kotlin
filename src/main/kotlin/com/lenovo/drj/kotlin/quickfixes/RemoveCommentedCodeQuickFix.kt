package com.lenovo.drj.kotlin.quickfixes

import com.intellij.codeInspection.LocalQuickFix
import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiComment
import com.intellij.psi.PsiWhiteSpace
import com.lenovo.drj.kotlin.utils.InspectionBundle

/**
 * Quick fix to remove commented-out code
 */
class RemoveCommentedCodeQuickFix : LocalQuickFix {
    
    override fun getName(): String = InspectionBundle.message("fix.remove.comment")
    
    override fun getFamilyName(): String = name
    
    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val element = descriptor.psiElement as? PsiComment ?: return
        
        val nextSibling = element.nextSibling
        if (nextSibling is PsiWhiteSpace) {
            val text = nextSibling.text
            if (text.startsWith("\n")) {
                nextSibling.delete()
            }
        }
        
        element.delete()
    }
}
