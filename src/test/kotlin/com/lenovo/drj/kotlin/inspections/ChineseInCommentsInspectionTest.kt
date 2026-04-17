package com.lenovo.drj.kotlin.inspections

import com.lenovo.drj.kotlin.inspections.localization.ChineseInCommentsInspection
import kotlin.test.assertTrue

class ChineseInCommentsInspectionTest : InspectionTestBase() {

    fun testDetectsChineseInComments() {
        myFixture.configureByText(
            "ChineseComment.kt",
            """
            class Sample {
                // 这是一个中文注释
                fun doWork() {}
            }
            """.trimIndent()
        )
        myFixture.enableInspections(ChineseInCommentsInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-CHN001]") == true &&
            it.description?.contains("Chinese characters") == true
        })
    }

    fun testIgnoresEnglishComments() {
        myFixture.configureByText(
            "EnglishComment.kt",
            """
            class Sample {
                // This is an English comment
                fun doWork() {}
            }
            """.trimIndent()
        )
        myFixture.enableInspections(ChineseInCommentsInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.none {
            it.description?.contains("[KT-CHN001]") == true
        })
    }

    fun testIgnoresCodeWithoutComments() {
        myFixture.configureByText(
            "NoComment.kt",
            """
            class Sample {
                val name = "hello"
                fun doWork() {}
            }
            """.trimIndent()
        )
        myFixture.enableInspections(ChineseInCommentsInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.none {
            it.description?.contains("[KT-CHN001]") == true
        })
    }
}
