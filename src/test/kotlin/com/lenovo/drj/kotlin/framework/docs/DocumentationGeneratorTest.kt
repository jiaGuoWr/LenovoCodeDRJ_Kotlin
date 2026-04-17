package com.lenovo.drj.kotlin.framework.docs

import com.lenovo.drj.kotlin.framework.annotation.DrjRule
import com.lenovo.drj.kotlin.framework.annotation.Severity
import com.lenovo.drj.kotlin.framework.model.RuleMetadata
import com.lenovo.drj.kotlin.framework.registry.RuleRegistryImpl
import com.lenovo.drj.kotlin.inspections.AbstractDrjInspection
import com.lenovo.drj.kotlin.inspections.RuleCategory
import com.intellij.codeInspection.ProblemsHolder
import org.jetbrains.kotlin.psi.KtVisitorVoid
import org.junit.Test
import kotlin.test.assertContains
import kotlin.test.assertTrue

class DocumentationGeneratorTest {

    @Test
    fun testGenerateReadme() {
        val registry = RuleRegistryImpl()

        // Register test rules
        registry.register(TestSecurityRule())
        registry.register(TestNamingRule())
        registry.register(TestLocalizationRule())

        val generator = DocumentationGenerator(registry)
        val readme = generator.generateReadme()

        // Verify content
        assertTrue(readme.contains("DRJ Kotlin Analyzer Rules"))
        assertTrue(readme.contains("Total rules: **3**"))
        assertTrue(readme.contains("KT-SEC001"))
        assertTrue(readme.contains("KT-NAME001"))
        assertTrue(readme.contains("KT-CHN001"))
        assertTrue(readme.contains("Security"))
        assertTrue(readme.contains("Naming"))
        assertTrue(readme.contains("Localization"))
    }

    @Test
    fun testGenerateHtml() {
        val registry = RuleRegistryImpl()
        registry.register(TestSecurityRule())

        val generator = DocumentationGenerator(registry)
        val html = generator.generateHtml()

        assertTrue(html.contains("<!DOCTYPE html>"))
        assertTrue(html.contains("KT-SEC001"))
        assertTrue(html.contains("</html>"))
    }

    @Test
    fun testRuleDetailsInMarkdown() {
        val registry = RuleRegistryImpl()
        registry.register(TestSecurityRule())

        val generator = DocumentationGenerator(registry)
        val readme = generator.generateReadme()

        assertTrue(readme.contains("### KT-SEC001"))
        assertTrue(readme.contains("❌ Problematic Code"))
        assertTrue(readme.contains("✅ Recommended Code"))
        assertTrue(readme.contains("val password = \"123\""))
        assertTrue(readme.contains("System.getenv"))
    }

    // Test inspection classes with @DrjRule
    @DrjRule(
        id = "KT-SEC001",
        category = RuleCategory.SECURITY,
        severity = Severity.ERROR,
        enabledByDefault = true,
        tags = ["security", "secret"],
        badExample = """
            val password = "123"
        """,
        goodExample = """
            val password = System.getenv("PASSWORD")
        """
    )
    class TestSecurityRule : AbstractDrjInspection() {
        override fun createVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): KtVisitorVoid {
            return object : KtVisitorVoid() {}
        }
    }

    @DrjRule(
        id = "KT-NAME001",
        category = RuleCategory.NAMING,
        severity = Severity.WARNING,
        enabledByDefault = true,
        tags = ["naming", "style"],
        badExample = """
            class user_service
        """,
        goodExample = """
            class UserService
        """
    )
    class TestNamingRule : AbstractDrjInspection() {
        override fun createVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): KtVisitorVoid {
            return object : KtVisitorVoid() {}
        }
    }

    @DrjRule(
        id = "KT-CHN001",
        category = RuleCategory.LOCALIZATION,
        severity = Severity.WARNING,
        enabledByDefault = true,
        tags = ["localization", "chinese"]
    )
    class TestLocalizationRule : AbstractDrjInspection() {
        override fun createVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): KtVisitorVoid {
            return object : KtVisitorVoid() {}
        }
    }
}
