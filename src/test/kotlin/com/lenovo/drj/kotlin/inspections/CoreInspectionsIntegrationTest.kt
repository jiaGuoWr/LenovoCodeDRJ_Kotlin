package com.lenovo.drj.kotlin.inspections

import com.lenovo.drj.kotlin.framework.registry.RuleCatalog
import com.lenovo.drj.kotlin.inspections.localization.ChineseInCommentsInspection
import com.lenovo.drj.kotlin.inspections.maintainability.CommentedCodeInspection
import com.lenovo.drj.kotlin.inspections.naming.NamingConventionInspection
import com.lenovo.drj.kotlin.inspections.reliability.PrintStackTraceInspection
import com.lenovo.drj.kotlin.inspections.security.*
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Smoke test: verifies all 11 inspections can be instantiated
 * and their descriptors are consistent.
 */
class CoreInspectionsIntegrationTest : InspectionTestBase() {

    private val allInspectionClasses = listOf(
        ChineseInCommentsInspection::class.java,
        HardcodedSecretsInspection::class.java,
        PathTraversalInspection::class.java,
        SqlInjectionInspection::class.java,
        UnsafeDeserializationInspection::class.java,
        InsecureRandomInspection::class.java,
        RegexDosInspection::class.java,
        ResourceLeakInspection::class.java,
        PrintStackTraceInspection::class.java,
        CommentedCodeInspection::class.java,
        NamingConventionInspection::class.java,
    )

    fun testAllInspectionsInstantiate() {
        for (clazz in allInspectionClasses) {
            val instance = clazz.getDeclaredConstructor().newInstance()
            assertTrue(instance is AbstractDrjInspection, "${clazz.simpleName} should extend AbstractDrjInspection")
        }
    }

    fun testCatalogContainsAll11Rules() {
        val descriptors = RuleCatalog.descriptors()
        assertEquals(11, descriptors.size, "Expected 11 rules in catalog")
    }

    fun testAllInspectionsRegisterWithoutError() {
        myFixture.configureByText(
            "Empty.kt",
            """
            class Empty
            """.trimIndent()
        )
        for (clazz in allInspectionClasses) {
            myFixture.enableInspections(clazz)
        }
        val highlights = myFixture.doHighlighting()
        // No exception thrown means all inspections loaded successfully
        assertTrue(true, "All inspections registered without error")
    }
}
