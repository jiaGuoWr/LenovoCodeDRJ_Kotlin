package com.lenovo.drj.kotlin.inspections

import com.lenovo.drj.kotlin.inspections.security.UnsafeDeserializationInspection
import kotlin.test.assertTrue

class UnsafeDeserializationInspectionTest : InspectionTestBase() {

    fun testDetectsObjectInputStreamConstruction() {
        myFixture.configureByText(
            "DeserRisk.kt",
            """
            import java.io.InputStream
            import java.io.ObjectInputStream
            class DeserRisk {
                fun deser(input: InputStream) {
                    val ois = ObjectInputStream(input)
                }
            }
            """.trimIndent()
        )
        myFixture.enableInspections(UnsafeDeserializationInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-SEC004]") == true &&
            it.description?.contains("deserialization", ignoreCase = true) == true
        })
    }

    fun testDetectsReadObjectCall() {
        myFixture.configureByText(
            "ReadObj.kt",
            """
            import java.io.ObjectInputStream
            import java.io.InputStream
            class ReadObj {
                fun deser(input: InputStream) {
                    val ois = ObjectInputStream(input)
                    ois.readObject()
                }
            }
            """.trimIndent()
        )
        myFixture.enableInspections(UnsafeDeserializationInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-SEC004]") == true
        })
    }

    fun testIgnoresSafeJsonDeserialization() {
        myFixture.configureByText(
            "SafeDeser.kt",
            """
            class SafeDeser {
                fun parse(json: String) {
                    val data = json.trim()
                }
            }
            """.trimIndent()
        )
        myFixture.enableInspections(UnsafeDeserializationInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.none {
            it.description?.contains("[KT-SEC004]") == true
        })
    }
}
