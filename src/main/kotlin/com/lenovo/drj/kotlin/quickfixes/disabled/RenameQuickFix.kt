package com.lenovo.drj.kotlin.quickfixes

import com.intellij.codeInspection.LocalQuickFix
import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiNameIdentifierOwner
import com.lenovo.drj.kotlin.utils.InspectionBundle
import org.jetbrains.kotlin.psi.KtPsiFactory

/**
 * Quick fix to rename an element to follow naming conventions
 */
class RenameQuickFix(private val suggestedName: String) : LocalQuickFix {
    
    override fun getName(): String = "${InspectionBundle.message("fix.rename")}: $suggestedName"
    
    override fun getFamilyName(): String = InspectionBundle.message("fix.rename")
    
    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val element = descriptor.psiElement
        val namedElement = element.parent as? PsiNameIdentifierOwner ?: return
        
        val factory = KtPsiFactory(project)
        val newNameIdentifier = factory.createNameIdentifier(suggestedName)
        
        namedElement.nameIdentifier?.replace(newNameIdentifier)
    }
}
