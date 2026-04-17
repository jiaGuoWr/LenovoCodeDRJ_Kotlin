package com.lenovo.drj.kotlin.inspections

import com.lenovo.drj.kotlin.inspections.security.ResourceLeakInspection
import kotlin.test.assertTrue

class ResourceLeakInspectionTest : InspectionTestBase() {

    fun testDetectsUnmanagedFileInputStream() {
        myFixture.configureByText(
            "Leak.kt",
            """
            import java.io.File
            import java.io.FileInputStream
            class Leak {
                fun read(file: File) {
                    val stream = FileInputStream(file)
                    stream.read()
                }
            }
            """.trimIndent()
        )
        myFixture.enableInspections(ResourceLeakInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-SEC007]") == true &&
            it.description?.contains("use", ignoreCase = true) == true
        })
    }

    fun testIgnoresResourceInUseBlock() {
        myFixture.configureByText(
            "SafeUse.kt",
            """
            import java.io.File
            import java.io.FileInputStream
            class SafeUse {
                fun read(file: File) {
                    FileInputStream(file).use { stream ->
                        stream.read()
                    }
                }
            }
            """.trimIndent()
        )
        myFixture.enableInspections(ResourceLeakInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.none {
            it.description?.contains("[KT-SEC007]") == true
        })
    }

    fun testIgnoresResourceInTryFinally() {
        myFixture.configureByText(
            "SafeFinally.kt",
            """
            import java.io.File
            import java.io.FileInputStream
            class SafeFinally {
                fun read(file: File) {
                    val stream = FileInputStream(file)
                    try {
                        stream.read()
                    } finally {
                        stream.close()
                    }
                }
            }
            """.trimIndent()
        )
        myFixture.enableInspections(ResourceLeakInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.none {
            it.description?.contains("[KT-SEC007]") == true
        })
    }
}
