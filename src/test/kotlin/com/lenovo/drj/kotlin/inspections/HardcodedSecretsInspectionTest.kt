package com.lenovo.drj.kotlin.inspections

import com.lenovo.drj.kotlin.inspections.security.HardcodedSecretsInspection
import kotlin.test.assertTrue

class HardcodedSecretsInspectionTest : InspectionTestBase() {

    fun testDetectsHardcodedPassword() {
        myFixture.configureByText(
            "Secrets.kt",
            """
            class Secrets {
                fun sample() {
                    val password = "MySecretPassword123"
                }
            }
            """.trimIndent()
        )
        myFixture.enableInspections(HardcodedSecretsInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-SEC001]") == true &&
            it.description?.contains("hardcoded sensitive") == true
        })
    }

    fun testDetectsHardcodedApiKey() {
        myFixture.configureByText(
            "ApiKeys.kt",
            """
            class ApiKeys {
                val apiKey = "sk-1234567890abcdef"
            }
            """.trimIndent()
        )
        myFixture.enableInspections(HardcodedSecretsInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-SEC001]") == true
        })
    }

    fun testIgnoresEnvironmentVariable() {
        myFixture.configureByText(
            "SafeSecrets.kt",
            """
            class SafeSecrets {
                val password = System.getenv("DB_PASSWORD")
            }
            """.trimIndent()
        )
        myFixture.enableInspections(HardcodedSecretsInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.none {
            it.description?.contains("[KT-SEC001]") == true
        })
    }

    fun testIgnoresPlaceholderValue() {
        myFixture.configureByText(
            "Placeholder.kt",
            """
            class Placeholder {
                val password = "todo"
                val apiKey = "change_me"
            }
            """.trimIndent()
        )
        myFixture.enableInspections(HardcodedSecretsInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.none {
            it.description?.contains("[KT-SEC001]") == true
        })
    }
}
