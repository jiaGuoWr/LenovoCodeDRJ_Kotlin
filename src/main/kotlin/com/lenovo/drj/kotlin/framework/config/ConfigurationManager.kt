package com.lenovo.drj.kotlin.framework.config

import com.intellij.openapi.components.Service
import com.intellij.openapi.project.Project
import com.lenovo.drj.kotlin.settings.DrjInspectionSettings
import com.lenovo.drj.kotlin.framework.model.RuleDescriptor

/**
 * Manages configuration loading and merging.
 * Provides a unified interface for accessing configuration.
 *
 * Configuration priority (high to low):
 * 1. Project-level .drj.yml file
 * 2. IDE project settings
 * 3. Default values
 */
@Service(Service.Level.PROJECT)
class ConfigurationManager(private val project: Project) {

    private val yamlLoader = YamlConfigurationLoader()
    private var cachedConfig: DrjConfiguration? = null

    /**
     * Gets the effective configuration for the project.
     * Loads and merges configurations from all sources.
     */
    fun getConfiguration(): DrjConfiguration {
        if (cachedConfig == null) {
            cachedConfig = loadConfiguration()
        }
        return cachedConfig!!
    }

    /**
     * Reloads configuration from all sources.
     * Call this when configuration files change.
     */
    fun reloadConfiguration() {
        cachedConfig = loadConfiguration()
    }

    /**
     * Gets configuration for a specific rule.
     */
    fun getRuleConfiguration(ruleId: String): RuleConfiguration {
        return getConfiguration().rules[ruleId] ?: RuleConfiguration()
    }

    /**
     * Checks if a rule is enabled.
     */
    fun isRuleEnabled(ruleId: String, defaultEnabled: Boolean = true): Boolean {
        return getRuleConfiguration(ruleId).isEnabled(defaultEnabled)
    }

    /**
     * Gets the effective severity for a rule.
     */
    fun getRuleSeverity(ruleId: String, defaultSeverity: com.lenovo.drj.kotlin.framework.annotation.Severity): com.lenovo.drj.kotlin.framework.annotation.Severity {
        return getRuleConfiguration(ruleId).getSeverity(defaultSeverity)
    }

    /**
     * Builds effective runtime context for a specific rule descriptor.
     */
    fun getRuntimeContext(descriptor: RuleDescriptor): InspectionRuntimeContext {
        val config = getConfiguration()
        val ruleConfig = config.rules[descriptor.id] ?: RuleConfiguration()
        return InspectionRuntimeContext(
            ruleId = descriptor.id,
            enabled = ruleConfig.isEnabled(descriptor.enabledByDefault),
            severity = ruleConfig.getSeverity(descriptor.severity),
            globalSettings = config.global,
            ruleConfiguration = ruleConfig
        )
    }

    private fun loadConfiguration(): DrjConfiguration {
        // 1. Load from .drj.yml file (highest priority)
        val fileConfig = yamlLoader.load(project)

        // 2. Load from IDE settings
        val ideConfig = loadIdeConfiguration()

        // 3. Default configuration (lowest priority)
        val defaultConfig = DrjConfiguration.default()

        // Merge in order: default <- IDE <- file
        return DrjConfiguration.merge(defaultConfig, ideConfig, fileConfig)
    }

    private fun loadIdeConfiguration(): DrjConfiguration {
        val settings = DrjInspectionSettings.getInstance(project)
        val state = settings.state

        val global = GlobalSettings(
            allowChineseInTestFiles = state.allowChineseInTestFiles,
            sensitiveVariablePatterns = state.sensitiveVariablePatterns,
            closeableTypes = state.closeableTypes,
            strictNamingConvention = state.strictNamingConvention
        )

        return DrjConfiguration(global = global)
    }

    companion object {
        @JvmStatic
        fun getInstance(project: Project): ConfigurationManager {
            return project.getService(ConfigurationManager::class.java)
        }
    }
}
