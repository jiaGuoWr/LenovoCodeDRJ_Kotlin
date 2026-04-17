package com.lenovo.drj.kotlin.inspections.maintainability

import com.intellij.codeInspection.ProblemsHolder
import com.intellij.psi.PsiComment
import com.intellij.psi.PsiFile
import com.intellij.psi.util.PsiTreeUtil
import com.lenovo.drj.kotlin.framework.annotation.DrjRule
import com.lenovo.drj.kotlin.framework.annotation.Severity
import com.lenovo.drj.kotlin.inspections.AbstractDrjInspection
import com.lenovo.drj.kotlin.inspections.RuleCategory
import com.lenovo.drj.kotlin.quickfixes.RemoveCommentedCodeQuickFix
import com.lenovo.drj.kotlin.utils.InspectionBundle
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.KtVisitorVoid

/**
 * KT-CODE001: Detects commented-out code.
 *
 * Comments should not contain commented-out code. Use version control for history.
 */
@DrjRule(
    id = "KT-CODE001",
    category = RuleCategory.MAINTAINABILITY,
    severity = Severity.WARNING,
    enabledByDefault = true,
    descriptionKey = "inspection.code001.description",
    tags = ["maintainability", "comments", "clean-code"],
    badExample = """
        // val oldData = fetchData()
        // process(oldData)
        val newData = fetchDataV2()
    """,
    goodExample = """
        // Use new data fetcher for better performance
        val newData = fetchDataV2()
    """
)
class CommentedCodeInspection : AbstractDrjInspection() {
    
    private val codePatterns = listOf(
        Regex("^\\s*(val|var|fun|class|interface|object|if|when|for|while|return|import|package)\\s+"),
        Regex("^\\s*\\w+\\s*=\\s*.+"),
        Regex("^\\s*\\w+\\s*\\(.*\\)\\s*$"),
        Regex("^\\s*\\w+\\.\\w+\\s*\\("),
        Regex("^\\s*\\{\\s*$"),
        Regex("^\\s*\\}\\s*$"),
        Regex("^\\s*\\w+\\s*->\\s*"),
        Regex("^\\s*@\\w+"),
        Regex("^\\s*override\\s+"),
        Regex("^\\s*private\\s+"),
        Regex("^\\s*public\\s+"),
        Regex("^\\s*protected\\s+"),
        Regex("^\\s*internal\\s+"),
    )
    
    private val notCodePatterns = listOf(
        Regex("^\\s*(TODO|FIXME|HACK|NOTE|XXX|REVIEW|BUG|WARN|WARNING)[:.]?", RegexOption.IGNORE_CASE),
        Regex("^\\s*@param\\s+"),
        Regex("^\\s*@return\\s*"),
        Regex("^\\s*@throws\\s+"),
        Regex("^\\s*@see\\s+"),
        Regex("^\\s*@author\\s*"),
        Regex("^\\s*@since\\s*"),
        Regex("^\\s*@version\\s*"),
        Regex("^\\s*Copyright"),
        Regex("^\\s*License"),
        Regex("^\\s*http[s]?://"),
        Regex("^\\s*\\d+\\."),
        Regex("^\\s*-\\s+\\w+"),
        Regex("^\\s*\\*\\s*"),
    )
    
    override fun getStaticDescription(): String {
        return InspectionBundle.message("inspection.code001.description")
    }
    
    override fun createVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): KtVisitorVoid {
        return object : KtVisitorVoid() {
            override fun visitKtFile(file: KtFile) {
                super.visitKtFile(file)
                checkCommentsInFile(file, holder)
            }
        }
    }
    
    private fun checkCommentsInFile(file: PsiFile, holder: ProblemsHolder) {
        val comments = PsiTreeUtil.collectElementsOfType(file, PsiComment::class.java)
        
        for (comment in comments) {
            if (looksLikeCode(comment.text)) {
                holder.registerProblem(
                    comment,
                    prefixedMessage(InspectionBundle.message("inspection.code001.message")),
                    RemoveCommentedCodeQuickFix()
                )
            }
        }
    }
    
    private fun looksLikeCode(commentText: String): Boolean {
        val lines = commentText.lines()
            .map { line ->
                line.trim()
                    .removePrefix("//")
                    .removePrefix("/*")
                    .removePrefix("*")
                    .removeSuffix("*/")
                    .trim()
            }
            .filter { it.isNotBlank() }
        
        if (lines.isEmpty()) return false
        
        var codeLineCount = 0
        var totalLines = 0
        
        for (line in lines) {
            if (line.isBlank()) continue
            totalLines++
            
            if (notCodePatterns.any { it.containsMatchIn(line) }) {
                continue
            }
            
            if (codePatterns.any { it.containsMatchIn(line) }) {
                codeLineCount++
            }
        }
        
        if (totalLines == 0) return false
        
        if (totalLines == 1) {
            return codeLineCount > 0 && lines[0].length > 10
        }
        
        return codeLineCount.toDouble() / totalLines >= 0.5
    }
}
