package com.lenovo.drj.kotlin.inspections

import com.lenovo.drj.kotlin.inspections.security.PathTraversalInspection
import kotlin.test.assertTrue

class PathTraversalInspectionTest : InspectionTestBase() {

    fun testDetectsUserInputInFileConstructor() {
        myFixture.configureByText(
            "PathRisk.kt",
            """
            import java.io.File
            class PathRisk {
                fun load(userInput: String) {
                    val file = File(userInput)
                }
            }
            """.trimIndent()
        )
        myFixture.enableInspections(PathTraversalInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-SEC002]") == true &&
            it.description?.contains("path traversal") == true
        })
    }

    fun testDetectsUserInputInFileInputStream() {
        myFixture.configureByText(
            "StreamRisk.kt",
            """
            import java.io.FileInputStream
            class StreamRisk {
                fun read(requestPath: String) {
                    val stream = FileInputStream(requestPath)
                }
            }
            """.trimIndent()
        )
        myFixture.enableInspections(PathTraversalInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-SEC002]") == true
        })
    }

    fun testIgnoresHardcodedPath() {
        myFixture.configureByText(
            "SafePath.kt",
            """
            import java.io.File
            class SafePath {
                fun load() {
                    val file = File("config/settings.txt")
                }
            }
            """.trimIndent()
        )
        myFixture.enableInspections(PathTraversalInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.none {
            it.description?.contains("[KT-SEC002]") == true
        })
    }
}
