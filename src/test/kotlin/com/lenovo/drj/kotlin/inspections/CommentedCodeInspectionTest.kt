package com.lenovo.drj.kotlin.inspections

import com.lenovo.drj.kotlin.inspections.maintainability.CommentedCodeInspection
import kotlin.test.assertTrue

class CommentedCodeInspectionTest : InspectionTestBase() {

    fun testDetectsCommentedOutCode() {
        myFixture.configureByText(
            "Commented.kt",
            """
            class Commented {
                // val oldData = fetchData()
                fun doWork() {}
            }
            """.trimIndent()
        )
        myFixture.enableInspections(CommentedCodeInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-CODE001]") == true &&
            it.description?.contains("contain code", ignoreCase = true) == true
        })
    }

    fun testIgnoresTodoComment() {
        myFixture.configureByText(
            "TodoComment.kt",
            """
            class TodoComment {
                // TODO: fix this later
                fun doWork() {}
            }
            """.trimIndent()
        )
        myFixture.enableInspections(CommentedCodeInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.none {
            it.description?.contains("[KT-CODE001]") == true
        })
    }

    fun testIgnoresNaturalLanguageComment() {
        myFixture.configureByText(
            "NormalComment.kt",
            """
            class NormalComment {
                // This method handles user data
                fun doWork() {}
            }
            """.trimIndent()
        )
        myFixture.enableInspections(CommentedCodeInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.none {
            it.description?.contains("[KT-CODE001]") == true
        })
    }
}
