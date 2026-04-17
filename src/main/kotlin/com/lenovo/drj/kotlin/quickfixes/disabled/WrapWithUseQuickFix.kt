package com.lenovo.drj.kotlin.quickfixes

import com.intellij.codeInspection.LocalQuickFix
import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.openapi.project.Project
import com.lenovo.drj.kotlin.utils.InspectionBundle
import org.jetbrains.kotlin.psi.KtBlockExpression
import org.jetbrains.kotlin.psi.KtProperty
import org.jetbrains.kotlin.psi.KtPsiFactory

/**
 * Quick fix to wrap resource creation with 'use' block
 */
class WrapWithUseQuickFix : LocalQuickFix {
    
    override fun getName(): String = InspectionBundle.message("fix.use.block")
    
    override fun getFamilyName(): String = name
    
    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val element = descriptor.psiElement
        val property = element.parent as? KtProperty ?: return
        
        val factory = KtPsiFactory(project)
        val initializer = property.initializer?.text ?: return
        val propertyName = property.name ?: return
        
        val containingBlock = property.parent as? KtBlockExpression ?: return
        val statements = containingBlock.statements
        val propertyIndex = statements.indexOf(property)
        
        val followingStatements = statements.drop(propertyIndex + 1)
            .takeWhile { statement ->
                statement.text.contains(propertyName)
            }
        
        val useBody = followingStatements.joinToString("\n") { it.text }
        
        val newExpression = factory.createExpression(
            "$initializer.use { $propertyName ->\n    $useBody\n}"
        )
        
        for (stmt in followingStatements.reversed()) {
            stmt.delete()
        }
        
        property.replace(newExpression)
    }
}
