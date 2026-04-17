package com.lenovo.drj.kotlin.framework.model

import com.lenovo.drj.kotlin.framework.annotation.DrjRule
import com.lenovo.drj.kotlin.framework.annotation.Severity
import com.lenovo.drj.kotlin.inspections.AbstractDrjInspection
import com.lenovo.drj.kotlin.inspections.RuleCategory

/**
 * Runtime-safe canonical descriptor for one inspection rule.
 */
data class RuleDescriptor(
    val id: String,
    val shortName: String,
    val category: RuleCategory,
    val severity: Severity,
    val enabledByDefault: Boolean,
    val displayNameKey: String,
    val descriptionKey: String,
    val tags: List<String>,
    val implementationClass: Class<out AbstractDrjInspection>
) {
    companion object {
        fun fromAnnotation(
            annotation: DrjRule,
            implementationClass: Class<out AbstractDrjInspection>
        ): RuleDescriptor {
            RuleNaming.validateRuleId(annotation.id)
            return RuleDescriptor(
                id = annotation.id,
                shortName = RuleNaming.shortName(annotation.id),
                category = annotation.category,
                severity = annotation.severity,
                enabledByDefault = annotation.enabledByDefault,
                displayNameKey = RuleNaming.displayNameKey(annotation.id),
                descriptionKey = annotation.descriptionKey.ifBlank { RuleNaming.descriptionKey(annotation.id) },
                tags = annotation.tags.toList(),
                implementationClass = implementationClass
            )
        }

        fun fromInspection(
            inspectionClass: Class<out AbstractDrjInspection>,
            fallbackInspection: AbstractDrjInspection? = null
        ): RuleDescriptor {
            val annotation = inspectionClass.getAnnotation(DrjRule::class.java)
            if (annotation != null) {
                return fromAnnotation(annotation, inspectionClass)
            }

            val inspection = fallbackInspection ?: inspectionClass.getDeclaredConstructor().newInstance()
            RuleNaming.validateRuleId(inspection.ruleId)
            return RuleDescriptor(
                id = inspection.ruleId,
                shortName = RuleNaming.shortName(inspection.ruleId),
                category = inspection.category,
                // Legacy non-annotated inspections often override only id/category.
                // Keep safe defaults here to avoid recursive descriptor bootstrapping.
                severity = Severity.WARNING,
                enabledByDefault = true,
                displayNameKey = RuleNaming.displayNameKey(inspection.ruleId),
                descriptionKey = RuleNaming.descriptionKey(inspection.ruleId),
                tags = emptyList(),
                implementationClass = inspectionClass
            )
        }
    }
}
