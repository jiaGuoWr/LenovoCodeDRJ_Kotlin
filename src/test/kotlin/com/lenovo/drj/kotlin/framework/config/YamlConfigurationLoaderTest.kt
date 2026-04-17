package com.lenovo.drj.kotlin.framework.config

import com.lenovo.drj.kotlin.framework.annotation.Severity
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class YamlConfigurationLoaderTest {

    private val loader = YamlConfigurationLoader()

    @Test
    fun testParseSimpleConfiguration() {
        val yaml = """
            version: "1.0"
            global:
              allowChineseInTestFiles: false
              strictNamingConvention: true
            rules:
              KT-SEC001:
                enabled: true
                severity: error
              KT-NAME001:
                enabled: false
        """.trimIndent()

        val config = loader.loadFromString(yaml)
        assertNotNull(config)

        assertEquals(false, config.global.allowChineseInTestFiles)
        assertEquals(true, config.global.strictNamingConvention)

        val sec001 = config.rules["KT-SEC001"]
        assertNotNull(sec001)
        assertEquals(true, sec001.enabled)
        assertEquals(Severity.ERROR, sec001.severity)

        val name001 = config.rules["KT-NAME001"]
        assertNotNull(name001)
        assertEquals(false, name001.enabled)
    }

    @Test
    fun testParseWithCustomPatterns() {
        val yaml = """
            rules:
              KT-SEC001:
                severity: warning
                customPatterns:
                  - "mySecret"
                  - "privateKey"
                options:
                  strictMode: true
                  maxLength: 100
        """.trimIndent()

        val config = loader.loadFromString(yaml)
        assertNotNull(config)

        val sec001 = config.rules["KT-SEC001"]
        assertNotNull(sec001)
        assertEquals(listOf("mySecret", "privateKey"), sec001.customPatterns)
        assertEquals(true, sec001.getOption("strictMode", false))
        assertEquals(100, sec001.getOption("maxLength", 0))
    }

    @Test
    fun testParseEmptyConfiguration() {
        val yaml = ""
        val config = loader.loadFromString(yaml)
        // Empty string returns null for SnakeYAML
        // But we should handle this gracefully
    }

    @Test
    fun testConfigurationMerge() {
        val base = DrjConfiguration(
            global = GlobalSettings(allowChineseInTestFiles = true),
            rules = mapOf("KT-SEC001" to RuleConfiguration(enabled = true))
        )

        val override = DrjConfiguration(
            global = GlobalSettings(allowChineseInTestFiles = false),
            rules = mapOf("KT-SEC001" to RuleConfiguration(severity = Severity.ERROR))
        )

        val merged = DrjConfiguration.merge(base, override)

        // Override takes precedence for global settings
        assertEquals(false, merged.global.allowChineseInTestFiles)

        // Rules are merged
        val sec001 = merged.rules["KT-SEC001"]
        assertNotNull(sec001)
        assertEquals(true, sec001.enabled) // from base
        assertEquals(Severity.ERROR, sec001.severity) // from override
    }

    @Test
    fun testRuleConfigurationIsEnabled() {
        val ruleConfig = RuleConfiguration(enabled = false)
        assertEquals(false, ruleConfig.isEnabled(defaultEnabled = true))
        assertEquals(false, ruleConfig.isEnabled(defaultEnabled = false))

        val ruleConfigNull = RuleConfiguration(enabled = null)
        assertEquals(true, ruleConfigNull.isEnabled(defaultEnabled = true))
        assertEquals(false, ruleConfigNull.isEnabled(defaultEnabled = false))
    }

    @Test
    fun testRuleConfigurationGetSeverity() {
        val ruleConfig = RuleConfiguration(severity = Severity.ERROR)
        assertEquals(Severity.ERROR, ruleConfig.getSeverity(defaultSeverity = Severity.WARNING))

        val ruleConfigNull = RuleConfiguration(severity = null)
        assertEquals(Severity.WARNING, ruleConfigNull.getSeverity(defaultSeverity = Severity.WARNING))
    }
}
