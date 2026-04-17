package com.lenovo.drj.kotlin.framework.registry

import com.lenovo.drj.kotlin.framework.annotation.DrjRule
import com.lenovo.drj.kotlin.framework.model.RuleMetadata
import com.lenovo.drj.kotlin.inspections.AbstractDrjInspection
import com.lenovo.drj.kotlin.inspections.RuleCategory
import org.reflections.Reflections
import org.reflections.scanners.Scanners
import org.reflections.util.ConfigurationBuilder

/**
 * Implementation of RuleRegistry using in-memory storage.
 */
class RuleRegistryImpl : RuleRegistry {
    private val rules = mutableMapOf<String, RuleMetadata>()

    override fun register(metadata: RuleMetadata) {
        rules[metadata.id] = metadata
    }

    override fun register(inspection: AbstractDrjInspection) {
        val metadata = RuleMetadata.fromInspection(inspection)
        register(metadata)
    }

    override fun scanAndRegister(packageName: String) {
        try {
            val reflections = Reflections(
                ConfigurationBuilder()
                    .forPackage(packageName)
                    .setScanners(Scanners.TypesAnnotated)
            )

            val annotatedClasses = reflections.getTypesAnnotatedWith(DrjRule::class.java)

            annotatedClasses.forEach { clazz ->
                if (AbstractDrjInspection::class.java.isAssignableFrom(clazz)) {
                    @Suppress("UNCHECKED_CAST")
                    val inspectionClass = clazz as Class<out AbstractDrjInspection>
                    val annotation = clazz.getAnnotation(DrjRule::class.java)
                    if (annotation != null) {
                        val metadata = RuleMetadata.fromAnnotation(annotation, inspectionClass)
                        register(metadata)
                    }
                }
            }
        } catch (e: Exception) {
            // Reflections library might not be available at runtime
            // Fall back to manual registration
            System.err.println("Warning: Could not scan for @DrjRule annotations: ${e.message}")
        }
    }

    override fun registerBuiltInRules() {
        RuleCatalog.descriptors().forEach { descriptor ->
            register(
                RuleMetadata(
                    id = descriptor.id,
                    category = descriptor.category,
                    severity = descriptor.severity,
                    enabledByDefault = descriptor.enabledByDefault,
                    tags = descriptor.tags,
                    descriptionKey = descriptor.descriptionKey,
                    quickFixKey = "",
                    badExample = "",
                    goodExample = "",
                    implementationClass = descriptor.implementationClass
                )
            )
        }
    }

    override fun getRule(id: String): RuleMetadata? = rules[id]

    override fun getRulesByCategory(category: RuleCategory): List<RuleMetadata> {
        return rules.values.filter { it.category == category }
    }

    override fun getAllRules(): List<RuleMetadata> = rules.values.toList()

    override fun getRulesByTag(tag: String): List<RuleMetadata> {
        return rules.values.filter { it.tags.contains(tag) }
    }

    override fun hasRule(id: String): Boolean = rules.containsKey(id)
}
