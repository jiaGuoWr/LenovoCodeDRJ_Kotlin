package com.lenovo.drj.kotlin.inspections

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.LocalInspectionToolSession
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.codeHighlighting.HighlightDisplayLevel
import com.intellij.psi.PsiElementVisitor
import com.lenovo.drj.kotlin.framework.config.ConfigurationManager
import com.lenovo.drj.kotlin.framework.config.InspectionRuntimeContext
import com.lenovo.drj.kotlin.framework.annotation.DrjRule
import com.lenovo.drj.kotlin.framework.annotation.Severity
import com.lenovo.drj.kotlin.framework.model.RuleDescriptor
import com.lenovo.drj.kotlin.framework.model.RuleNaming
import com.lenovo.drj.kotlin.utils.InspectionBundle
import org.jetbrains.kotlin.psi.KtVisitorVoid

/**
 * Base class for all DRJ Kotlin inspections.
 * Provides common functionality and configuration options.
 *
 * Two ways to define rule metadata:
 * 1. Override abstract properties (legacy way)
 * 2. Use @DrjRule annotation (recommended)
 *
 * Note: Uses LocalInspectionTool instead of AbstractKotlinInspection for K1/K2 compatibility.
 */
abstract class AbstractDrjInspection : LocalInspectionTool() {
    private val descriptor: RuleDescriptor by lazy { RuleDescriptor.fromInspection(this::class.java, this) }

    /**
     * The unique rule ID (e.g., "KT-SEC001")
     * Override this property OR use @DrjRule annotation.
     */
    open val ruleId: String
        get() = descriptor.id

    /**
     * The rule category (e.g., "Security", "Naming")
     * Override this property OR use @DrjRule annotation.
     */
    open val category: RuleCategory
        get() = descriptor.category

    /**
     * The severity level of this inspection.
     * Override this property OR use @DrjRule annotation.
     */
    open val severity: Severity
        get() = descriptor.severity

    /**
     * Whether this inspection is enabled by default.
     * Override this property OR use @DrjRule annotation.
     */
    open val enabledByDefault: Boolean
        get() = descriptor.enabledByDefault

    /**
     * Creates the visitor for this inspection.
     */
    abstract fun createVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): KtVisitorVoid

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean, session: LocalInspectionToolSession): PsiElementVisitor {
        if (!runtimeContext(holder).enabled) {
            return PsiElementVisitor.EMPTY_VISITOR
        }
        return createVisitor(holder, isOnTheFly)
    }

    override fun isEnabledByDefault(): Boolean = descriptor.enabledByDefault

    override fun getDefaultLevel(): HighlightDisplayLevel = when (descriptor.severity) {
        Severity.ERROR -> HighlightDisplayLevel.ERROR
        Severity.WARNING -> HighlightDisplayLevel.WARNING
        Severity.WEAK_WARNING -> HighlightDisplayLevel.WEAK_WARNING
        Severity.INFORMATION -> HighlightDisplayLevel.WEAK_WARNING
    }

    /**
     * Generates shortName from ruleId.
     * Example: "KT-SEC001" -> "KtHardcodedSecrets"
     */
    override fun getShortName(): String {
        return descriptor.shortName
    }

    override fun getDisplayName(): String {
        return InspectionBundle.message(descriptor.displayNameKey)
    }

    override fun getStaticDescription(): String {
        return InspectionBundle.message(descriptor.descriptionKey)
    }

    protected fun prefixedMessage(message: String): String {
        return "[$ruleId] $message"
    }

    /**
     * Effective rule context after merging IDE settings and .drj.yml.
     */
    protected fun runtimeContext(holder: ProblemsHolder): InspectionRuntimeContext {
        return try {
            ConfigurationManager.getInstance(holder.project).getRuntimeContext(descriptor)
        } catch (_: Throwable) {
            InspectionRuntimeContext(
                ruleId = descriptor.id,
                enabled = descriptor.enabledByDefault,
                severity = descriptor.severity,
                globalSettings = com.lenovo.drj.kotlin.framework.config.GlobalSettings(),
                ruleConfiguration = com.lenovo.drj.kotlin.framework.config.RuleConfiguration()
            )
        }
    }

    companion object {
        /**
         * Generates shortName from rule ID.
         * KT-SEC001 -> KtSec001
         * KT-NAME001 -> KtName001
         */
        fun generateShortName(ruleId: String): String {
            return RuleNaming.shortName(ruleId)
        }

        /**
         * Maps framework Severity to IntelliJ HighlightDisplayLevel.
         */
        fun Severity.toHighlightDisplayLevel(): com.intellij.codeInspection.ProblemHighlightType {
            return when (this) {
                Severity.ERROR -> com.intellij.codeInspection.ProblemHighlightType.GENERIC_ERROR
                Severity.WARNING -> com.intellij.codeInspection.ProblemHighlightType.GENERIC_ERROR_OR_WARNING
                Severity.WEAK_WARNING -> com.intellij.codeInspection.ProblemHighlightType.WEAK_WARNING
                Severity.INFORMATION -> com.intellij.codeInspection.ProblemHighlightType.INFORMATION
            }
        }
    }
}

/**
 * Categories for DRJ rules
 */
enum class RuleCategory(val displayName: String) {
    LOCALIZATION("Localization"),
    SECURITY("Security"),
    RELIABILITY("Reliability"),
    MAINTAINABILITY("Maintainability"),
    NAMING("Naming")
}
