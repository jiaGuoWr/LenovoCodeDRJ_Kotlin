package com.lenovo.drj.kotlin.inspections

import com.lenovo.drj.kotlin.inspections.naming.NamingConventionInspection
import kotlin.test.assertTrue

class NamingConventionInspectionTest : InspectionTestBase() {

    fun testDetectsNonPascalCaseClass() {
        myFixture.configureByText(
            "BadClass.kt",
            """
            class user_service
            """.trimIndent()
        )
        myFixture.enableInspections(NamingConventionInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-NAME001]") == true &&
            it.description?.contains("PascalCase") == true
        })
    }

    fun testDetectsNonCamelCaseFunction() {
        myFixture.configureByText(
            "BadFunc.kt",
            """
            class Sample {
                fun GetUserData() {}
            }
            """.trimIndent()
        )
        myFixture.enableInspections(NamingConventionInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-NAME001]") == true &&
            it.description?.contains("camelCase") == true
        })
    }

    fun testDetectsNonScreamingSnakeCaseConst() {
        myFixture.configureByText(
            "BadConst.kt",
            """
            class Sample {
                companion object {
                    const val maxSize = 100
                }
            }
            """.trimIndent()
        )
        myFixture.enableInspections(NamingConventionInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-NAME001]") == true &&
            it.description?.contains("SCREAMING_SNAKE_CASE") == true
        })
    }

    fun testIgnoresCorrectNaming() {
        myFixture.configureByText(
            "GoodNaming.kt",
            """
            class UserService {
                fun getUserData() {}
                companion object {
                    const val MAX_SIZE = 100
                }
            }
            """.trimIndent()
        )
        myFixture.enableInspections(NamingConventionInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.none {
            it.description?.contains("[KT-NAME001]") == true
        })
    }

    fun testIgnoresTestFunctions() {
        myFixture.configureByText(
            "TestFunc.kt",
            """
            import org.junit.Test
            class SampleTest {
                @Test
                fun `user login should succeed`() {}
            }
            """.trimIndent()
        )
        myFixture.enableInspections(NamingConventionInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.none {
            it.description?.contains("[KT-NAME001]") == true &&
            it.description?.contains("camelCase") == true
        })
    }
}
