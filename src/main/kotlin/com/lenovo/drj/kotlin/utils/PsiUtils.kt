package com.lenovo.drj.kotlin.utils

import com.intellij.psi.PsiComment
import com.intellij.psi.PsiElement
import com.intellij.psi.util.PsiTreeUtil
import org.jetbrains.kotlin.psi.*
import org.jetbrains.kotlin.psi.psiUtil.getParentOfType

/**
 * Utility functions for working with PSI elements
 */
object PsiUtils {
    
    /**
     * Checks if a string literal is a hardcoded string (not from resource/config)
     */
    fun isHardcodedString(element: KtStringTemplateExpression): Boolean {
        if (element.hasInterpolation()) return false
        val text = element.plainContent
        return text.isNotBlank() && text.length > 3
    }
    
    /**
     * Gets the plain content of a string template without quotes
     */
    val KtStringTemplateExpression.plainContent: String
        get() {
            val entries = this.entries
            if (entries.size == 1 && entries[0] is KtLiteralStringTemplateEntry) {
                return entries[0].text
            }
            return this.text.removeSurrounding("\"").removeSurrounding("\"\"\"")
        }
    
    /**
     * Checks if expression has string interpolation
     */
    fun KtStringTemplateExpression.hasInterpolation(): Boolean {
        return entries.any { it is KtStringTemplateEntryWithExpression }
    }
    
    /**
     * Gets the containing function of an element
     */
    fun getContainingFunction(element: PsiElement): KtNamedFunction? {
        return element.getParentOfType(true)
    }
    
    /**
     * Gets the containing class of an element
     */
    fun getContainingClass(element: PsiElement): KtClass? {
        return element.getParentOfType(true)
    }
    
    /**
     * Checks if element is inside a catch block
     */
    fun isInsideCatchBlock(element: PsiElement): Boolean {
        return element.getParentOfType<KtCatchClause>(true) != null
    }
    
    /**
     * Checks if element is inside a try block
     */
    fun isInsideTryBlock(element: PsiElement): Boolean {
        return element.getParentOfType<KtTryExpression>(true) != null
    }
    
    /**
     * Gets all comments in a file
     */
    fun getAllComments(file: KtFile): List<PsiComment> {
        return PsiTreeUtil.collectElementsOfType(file, PsiComment::class.java).toList()
    }
    
    /**
     * Checks if a property is a constant (val with compile-time value)
     */
    fun isConstant(property: KtProperty): Boolean {
        return property.hasModifier(org.jetbrains.kotlin.lexer.KtTokens.CONST_KEYWORD)
    }
    
    /**
     * Gets the receiver type name for a call expression
     */
    fun getReceiverTypeName(callExpression: KtCallExpression): String? {
        val dotQualifiedExpression = callExpression.parent as? KtDotQualifiedExpression
        return dotQualifiedExpression?.receiverExpression?.text
    }
    
    /**
     * Checks if expression is inside a 'use' block
     */
    fun isInsideUseBlock(element: PsiElement): Boolean {
        var parent = element.parent
        while (parent != null) {
            if (parent is KtCallExpression) {
                val callee = parent.calleeExpression?.text
                if (callee == "use" || callee == "useLines" || callee == "buffered") {
                    return true
                }
            }
            if (parent is KtDotQualifiedExpression) {
                val selector = parent.selectorExpression
                if (selector is KtCallExpression && 
                    (selector.calleeExpression?.text == "use" || 
                     selector.calleeExpression?.text == "useLines")) {
                    return true
                }
            }
            parent = parent.parent
        }
        return false
    }
}
