package com.lenovo.drj.kotlin.framework.registry

import com.intellij.openapi.components.Service
import com.intellij.openapi.project.Project
import com.lenovo.drj.kotlin.framework.model.RuleMetadata
import com.lenovo.drj.kotlin.inspections.AbstractDrjInspection
import com.lenovo.drj.kotlin.inspections.RuleCategory

/**
 * Central registry for all DRJ inspection rules.
 * Manages rule registration, discovery, and querying.
 */
interface RuleRegistry {

    /**
     * Registers a single rule.
     */
    fun register(metadata: RuleMetadata)

    /**
     * Registers all rules from an inspection instance.
     * Used for backward compatibility with legacy rules.
     */
    fun register(inspection: AbstractDrjInspection)

    /**
     * Scans a package for classes with @DrjRule annotation and registers them.
     */
    fun scanAndRegister(packageName: String)

    /**
     * Registers all built-in inspections from RuleCatalog.
     */
    fun registerBuiltInRules()

    /**
     * Gets a rule by its ID.
     * @return RuleMetadata or null if not found
     */
    fun getRule(id: String): RuleMetadata?

    /**
     * Gets all rules in a specific category.
     */
    fun getRulesByCategory(category: RuleCategory): List<RuleMetadata>

    /**
     * Gets all registered rules.
     */
    fun getAllRules(): List<RuleMetadata>

    /**
     * Gets rules by tag.
     */
    fun getRulesByTag(tag: String): List<RuleMetadata>

    /**
     * Checks if a rule is registered.
     */
    fun hasRule(id: String): Boolean

    companion object {
        @JvmStatic
        fun getInstance(): RuleRegistry {
            return RuleRegistryImpl()
        }
    }
}

/**
 * Service-level registry that persists across the IDE lifecycle.
 */
@Service(Service.Level.APP)
class RuleRegistryService {
    private val registry: RuleRegistry = RuleRegistryImpl()

    fun getRegistry(): RuleRegistry = registry
}
