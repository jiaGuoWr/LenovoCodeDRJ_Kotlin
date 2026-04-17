package com.lenovo.drj.kotlin.framework

import com.lenovo.drj.kotlin.framework.annotation.DrjRule
import com.lenovo.drj.kotlin.framework.annotation.Severity
import com.lenovo.drj.kotlin.framework.model.RuleMetadata
import com.lenovo.drj.kotlin.framework.registry.RuleRegistryImpl
import com.lenovo.drj.kotlin.inspections.AbstractDrjInspection
import com.lenovo.drj.kotlin.inspections.RuleCategory
import com.intellij.codeInspection.ProblemsHolder
import org.jetbrains.kotlin.psi.KtVisitorVoid
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class RuleRegistryTest {

    @Test
    fun testRegisterRuleWithAnnotation() {
        val registry = RuleRegistryImpl()
        val inspection = TestInspectionWithAnnotation()

        registry.register(inspection)

        val metadata = registry.getRule("KT-TEST001")
        assertNotNull(metadata)
        assertEquals("KT-TEST001", metadata.id)
        assertEquals(RuleCategory.SECURITY, metadata.category)
        assertEquals(Severity.ERROR, metadata.severity)
        assertEquals(listOf("test", "security"), metadata.tags)
    }

    @Test
    fun testRegisterRuleWithoutAnnotation() {
        val registry = RuleRegistryImpl()
        val inspection = TestInspectionWithoutAnnotation()

        registry.register(inspection)

        val metadata = registry.getRule("KT-TEST002")
        assertNotNull(metadata)
        assertEquals("KT-TEST002", metadata.id)
        assertEquals(RuleCategory.NAMING, metadata.category)
        assertEquals(Severity.WARNING, metadata.severity) // default
        assertTrue(metadata.tags.isEmpty())
    }

    @Test
    fun testGetRulesByCategory() {
        val registry = RuleRegistryImpl()

        registry.register(TestInspectionWithAnnotation())
        registry.register(TestInspectionWithoutAnnotation())

        val securityRules = registry.getRulesByCategory(RuleCategory.SECURITY)
        assertEquals(1, securityRules.size)
        assertEquals("KT-TEST001", securityRules[0].id)

        val namingRules = registry.getRulesByCategory(RuleCategory.NAMING)
        assertEquals(1, namingRules.size)
        assertEquals("KT-TEST002", namingRules[0].id)
    }

    @Test
    fun testGetRulesByTag() {
        val registry = RuleRegistryImpl()

        registry.register(TestInspectionWithAnnotation())

        val securityRules = registry.getRulesByTag("security")
        assertEquals(1, securityRules.size)

        val testRules = registry.getRulesByTag("test")
        assertEquals(1, testRules.size)

        val nonExistentRules = registry.getRulesByTag("nonexistent")
        assertTrue(nonExistentRules.isEmpty())
    }

    @Test
    fun testGenerateShortName() {
        assertEquals("KtSec001", AbstractDrjInspection.generateShortName("KT-SEC001"))
        assertEquals("KtName001", AbstractDrjInspection.generateShortName("KT-NAME001"))
        assertEquals("KtChn001", AbstractDrjInspection.generateShortName("KT-CHN001"))
    }

    @Test
    fun testRegisterBuiltInRules() {
        val registry = RuleRegistryImpl()
        registry.registerBuiltInRules()
        assertTrue(registry.getAllRules().isNotEmpty())
        assertNotNull(registry.getRule("KT-SEC001"))
    }

    // Test inspection with @DrjRule annotation
    @DrjRule(
        id = "KT-TEST001",
        category = RuleCategory.SECURITY,
        severity = Severity.ERROR,
        enabledByDefault = true,
        tags = ["test", "security"],
        badExample = "val password = \"123\"",
        goodExample = "val password = getPassword()"
    )
    class TestInspectionWithAnnotation : AbstractDrjInspection() {
        override fun createVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): KtVisitorVoid {
            return object : KtVisitorVoid() {}
        }
    }

    // Test inspection without @DrjRule annotation (legacy style)
    class TestInspectionWithoutAnnotation : AbstractDrjInspection() {
        override val ruleId: String = "KT-TEST002"
        override val category: RuleCategory = RuleCategory.NAMING

        override fun createVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): KtVisitorVoid {
            return object : KtVisitorVoid() {}
        }
    }
}
