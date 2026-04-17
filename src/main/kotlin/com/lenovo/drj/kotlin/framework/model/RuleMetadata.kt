package com.lenovo.drj.kotlin.framework.model

import com.lenovo.drj.kotlin.framework.annotation.DrjRule
import com.lenovo.drj.kotlin.framework.annotation.Severity
import com.lenovo.drj.kotlin.inspections.AbstractDrjInspection
import com.lenovo.drj.kotlin.inspections.RuleCategory

/**
 * Metadata descriptor for a DRJ inspection rule.
 * Contains all information needed for registration and documentation.
 */
data class RuleMetadata(
    /** Unique rule identifier */
    val id: String,

    /** Rule category */
    val category: RuleCategory,

    /** Severity level */
    val severity: Severity,

    /** Whether enabled by default */
    val enabledByDefault: Boolean,

    /** Tags for filtering */
    val tags: List<String>,

    /** Description resource key */
    val descriptionKey: String,

    /** Quick fix resource key */
    val quickFixKey: String,

    /** Non-compliant code example */
    val badExample: String,

    /** Compliant code example */
    val goodExample: String,

    /** The inspection implementation class */
    val implementationClass: Class<out AbstractDrjInspection>
) {
    companion object {
        /**
         * Creates RuleMetadata from @DrjRule annotation.
         */
        fun fromAnnotation(
            annotation: DrjRule,
            implementationClass: Class<out AbstractDrjInspection>
        ): RuleMetadata {
            return fromDescriptor(RuleDescriptor.fromAnnotation(annotation, implementationClass), annotation)
        }

        /**
         * Creates RuleMetadata from inspection instance.
         * Used for legacy rules without @DrjRule annotation.
         */
        fun fromInspection(inspection: AbstractDrjInspection): RuleMetadata {
            val clazz = inspection::class.java
            val annotation = clazz.getAnnotation(DrjRule::class.java)
            val descriptor = RuleDescriptor.fromInspection(clazz, inspection)
            return fromDescriptor(descriptor, annotation)
        }

        private fun fromDescriptor(descriptor: RuleDescriptor, annotation: DrjRule?): RuleMetadata {
            return RuleMetadata(
                id = descriptor.id,
                category = descriptor.category,
                severity = descriptor.severity,
                enabledByDefault = descriptor.enabledByDefault,
                tags = descriptor.tags,
                descriptionKey = descriptor.descriptionKey,
                quickFixKey = annotation?.quickFixKey.orEmpty(),
                badExample = annotation?.badExample.orEmpty(),
                goodExample = annotation?.goodExample.orEmpty(),
                implementationClass = descriptor.implementationClass
            )
        }
    }
}
