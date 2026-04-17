package com.lenovo.drj.kotlin.inspections

import com.lenovo.drj.kotlin.inspections.reliability.PrintStackTraceInspection
import kotlin.test.assertTrue

class PrintStackTraceInspectionTest : InspectionTestBase() {

    fun testDetectsPrintStackTraceInCatch() {
        myFixture.configureByText(
            "StackTrace1.kt",
            """
            class StackTrace1 {
                fun doWork() {
                    try {
                        throw RuntimeException()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            """.trimIndent()
        )
        myFixture.enableInspections(PrintStackTraceInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-EXC001]") == true &&
            it.description?.contains("logging", ignoreCase = true) == true
        })
    }

    fun testDetectsDotQualifiedPrintStackTrace() {
        myFixture.configureByText(
            "StackTrace2.kt",
            """
            class StackTrace2 {
                fun handle(e: Exception) {
                    e.printStackTrace()
                }
            }
            """.trimIndent()
        )
        myFixture.enableInspections(PrintStackTraceInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-EXC001]") == true
        })
    }

    fun testDetectsPrintStackTraceInCatchWithReceiver() {
        myFixture.configureByText(
            "StackTrace3.kt",
            """
            class StackTrace3 {
                fun doWork() {
                    try {
                        throw IllegalStateException()
                    } catch (ex: Exception) {
                        ex.printStackTrace()
                    }
                }
            }
            """.trimIndent()
        )
        myFixture.enableInspections(PrintStackTraceInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-EXC001]") == true
        })
    }

    fun testIgnoresProperLogging() {
        myFixture.configureByText(
            "SafeLogging.kt",
            """
            class SafeLogging {
                fun handle(e: Exception) {
                    println("Error: " + e.message)
                }
            }
            """.trimIndent()
        )
        myFixture.enableInspections(PrintStackTraceInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.none {
            it.description?.contains("[KT-EXC001]") == true
        })
    }
}
