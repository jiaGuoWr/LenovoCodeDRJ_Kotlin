package com.lenovo.drj.kotlin.inspections.localization

import com.intellij.codeInspection.ProblemsHolder
import com.intellij.psi.PsiComment
import com.intellij.psi.PsiElementVisitor
import com.intellij.psi.PsiFile
import com.intellij.psi.util.PsiTreeUtil
import com.lenovo.drj.kotlin.framework.annotation.DrjRule
import com.lenovo.drj.kotlin.framework.annotation.Severity
import com.lenovo.drj.kotlin.inspections.AbstractDrjInspection
import com.lenovo.drj.kotlin.inspections.RuleCategory
import com.lenovo.drj.kotlin.utils.InspectionBundle
import com.lenovo.drj.kotlin.utils.PatternUtils
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.KtVisitorVoid

/**
 * KT-CHN001: Detects Chinese characters in comments.
 *
 * Code comments should be in English for international team collaboration.
 */
@DrjRule(
    id = "KT-CHN001",
    category = RuleCategory.LOCALIZATION,
    severity = Severity.WARNING,
    enabledByDefault = true,
    descriptionKey = "inspection.chn001.description",
    tags = ["localization", "chinese", "i18n", "comments"],
    badExample = """
        // 这是一个示例方法
        fun example() { }
    """,
    goodExample = """
        // This is an example method
        fun example() { }
    """
)
class ChineseInCommentsInspection : AbstractDrjInspection() {
    
    override fun createVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): KtVisitorVoid {
        val context = runtimeContext(holder)
        return object : KtVisitorVoid() {
            override fun visitKtFile(file: KtFile) {
                super.visitKtFile(file)
                if (context.globalSettings.allowChineseInTestFiles && isTestFile(file)) return
                checkCommentsInFile(file, holder)
            }
        }
    }
    
    private fun checkCommentsInFile(file: PsiFile, holder: ProblemsHolder) {
        val comments = PsiTreeUtil.collectElementsOfType(file, PsiComment::class.java)
        
        for (comment in comments) {
            val text = comment.text
            if (PatternUtils.containsChinese(text)) {
                val chineseTexts = PatternUtils.extractChinese(text)
                val preview = chineseTexts.take(3).joinToString(", ") { 
                    if (it.length > 20) it.take(20) + "..." else it 
                }
                
                holder.registerProblem(
                    comment,
                    prefixedMessage(InspectionBundle.message("inspection.chn001.message", preview))
                )
            }
        }
    }

    private fun isTestFile(file: PsiFile): Boolean {
        val name = file.name.lowercase()
        if (name.endsWith("test.kt")) return true
        val path = file.virtualFile?.path?.lowercase().orEmpty()
        return "/test/" in path || "/androidtest/" in path
    }
}
