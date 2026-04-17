package com.lenovo.drj.kotlin.inspections

import com.lenovo.drj.kotlin.inspections.security.InsecureRandomInspection
import kotlin.test.assertTrue

class InsecureRandomInspectionTest : InspectionTestBase() {

    fun testDetectsRandomInSecurityContext() {
        myFixture.configureByText(
            "InsecureRandom.kt",
            """
            import java.util.Random
            class InsecureRandom {
                fun generateToken(): Int {
                    val random = Random()
                    val token = random.nextInt()
                    return token
                }
            }
            """.trimIndent()
        )
        myFixture.enableInspections(InsecureRandomInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-SEC005]") == true &&
            it.description?.contains("SecureRandom") == true
        })
    }

    fun testDetectsRandomInSensitiveProperty() {
        myFixture.configureByText(
            "SensitiveProp.kt",
            """
            import java.util.Random
            class SensitiveProp {
                val secretKeyGenerator = Random()
            }
            """.trimIndent()
        )
        myFixture.enableInspections(InsecureRandomInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-SEC005]") == true
        })
    }

    fun testIgnoresRandomInNonSecurityContext() {
        myFixture.configureByText(
            "SafeRandom.kt",
            """
            import java.util.Random
            class SafeRandom {
                fun rollDice(): Int {
                    val random = Random()
                    return random.nextInt(6) + 1
                }
            }
            """.trimIndent()
        )
        myFixture.enableInspections(InsecureRandomInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.none {
            it.description?.contains("[KT-SEC005]") == true
        })
    }
}
