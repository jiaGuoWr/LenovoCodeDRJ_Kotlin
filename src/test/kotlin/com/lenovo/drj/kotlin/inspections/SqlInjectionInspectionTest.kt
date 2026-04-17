package com.lenovo.drj.kotlin.inspections

import com.lenovo.drj.kotlin.inspections.security.SqlInjectionInspection
import kotlin.test.assertTrue

class SqlInjectionInspectionTest : InspectionTestBase() {

    fun testDetectsStringConcatenationInSql() {
        myFixture.configureByText(
            "SqlConcat.kt",
            """
            class SqlConcat {
                fun query(name: String, stmt: java.sql.Statement) {
                    stmt.executeQuery("SELECT * FROM users WHERE name = '" + name + "'")
                }
            }
            """.trimIndent()
        )
        myFixture.enableInspections(SqlInjectionInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-SEC003]") == true &&
            it.description?.contains("SQL injection", ignoreCase = true) == true
        })
    }

    fun testDetectsStringTemplateInSql() {
        myFixture.configureByText(
            "SqlTemplate.kt",
            """
            class SqlTemplate {
                fun query(userId: String, stmt: java.sql.Statement) {
                    stmt.executeQuery("SELECT * FROM users WHERE id = ${'$'}userId")
                }
            }
            """.trimIndent()
        )
        myFixture.enableInspections(SqlInjectionInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.any {
            it.description?.contains("[KT-SEC003]") == true
        })
    }

    fun testIgnoresParameterizedQuery() {
        myFixture.configureByText(
            "SafeSql.kt",
            """
            class SafeSql {
                fun query(conn: java.sql.Connection, name: String) {
                    val ps = conn.prepareStatement("SELECT * FROM users WHERE name = ?")
                    ps.setString(1, name)
                    ps.executeQuery()
                }
            }
            """.trimIndent()
        )
        myFixture.enableInspections(SqlInjectionInspection::class.java)
        val highlights = myFixture.doHighlighting()
        assertTrue(highlights.none {
            it.description?.contains("[KT-SEC003]") == true
        })
    }
}
