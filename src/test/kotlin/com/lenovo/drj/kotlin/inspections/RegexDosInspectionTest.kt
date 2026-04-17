package com.lenovo.drj.kotlin.inspections

import com.lenovo.drj.kotlin.inspections.security.RegexDosInspection
import kotlin.test.assertTrue

class RegexDosInspectionTest : InspectionTestBase() {

    fun testDetectsNestedQuantifierWithToRegex() {
        myFixture.configureByText(
            "ReDoS1.kt",
            """
            class ReDoS1 {
                val pattern = "(a+)+".toRegex()
            }
            """.trimIndent()
        )
        myFixture.enableInspections(RegexDosInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-SEC006]") == true &&
            it.description?.contains("regex pattern", ignoreCase = true) == true
        })
    }

    fun testDetectsNestedQuantifierWithRegexConstructor() {
        myFixture.configureByText(
            "ReDoS2.kt",
            """
            class ReDoS2 {
                val pattern = Regex("(a+)+")
            }
            """.trimIndent()
        )
        myFixture.enableInspections(RegexDosInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-SEC006]") == true
        })
    }

    fun testDetectsStarPlusPattern() {
        myFixture.configureByText(
            "ReDoS3.kt",
            """
            class ReDoS3 {
                val pattern = "(a*)+".toRegex()
            }
            """.trimIndent()
        )
        myFixture.enableInspections(RegexDosInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-SEC006]") == true
        })
    }

    fun testDetectsAlternationQuantifier() {
        myFixture.configureByText(
            "ReDoS4.kt",
            """
            class ReDoS4 {
                val pattern = "(a|b)+".toRegex()
            }
            """.trimIndent()
        )
        myFixture.enableInspections(RegexDosInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-SEC006]") == true
        })
    }

    fun testIgnoresSafeRegexWithToRegex() {
        myFixture.configureByText(
            "SafeRegex1.kt",
            """
            class SafeRegex1 {
                val pattern = "^[a-zA-Z]+$".toRegex()
            }
            """.trimIndent()
        )
        myFixture.enableInspections(RegexDosInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.none {
            it.description?.contains("[KT-SEC006]") == true
        })
    }

    fun testIgnoresSafeRegexWithConstructor() {
        myFixture.configureByText(
            "SafeRegex2.kt",
            """
            class SafeRegex2 {
                val pattern = Regex("[0-9]+")
            }
            """.trimIndent()
        )
        myFixture.enableInspections(RegexDosInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.none {
            it.description?.contains("[KT-SEC006]") == true
        })
    }
}
