package com.lenovo.drj.kotlin.framework.registry

import com.lenovo.drj.kotlin.framework.model.RuleDescriptor
import com.lenovo.drj.kotlin.inspections.AbstractDrjInspection
import com.lenovo.drj.kotlin.inspections.localization.ChineseInCommentsInspection
import com.lenovo.drj.kotlin.inspections.maintainability.CommentedCodeInspection
import com.lenovo.drj.kotlin.inspections.naming.NamingConventionInspection
import com.lenovo.drj.kotlin.inspections.reliability.PrintStackTraceInspection
import com.lenovo.drj.kotlin.inspections.security.HardcodedSecretsInspection
import com.lenovo.drj.kotlin.inspections.security.InsecureRandomInspection
import com.lenovo.drj.kotlin.inspections.security.PathTraversalInspection
import com.lenovo.drj.kotlin.inspections.security.RegexDosInspection
import com.lenovo.drj.kotlin.inspections.security.ResourceLeakInspection
import com.lenovo.drj.kotlin.inspections.security.SqlInjectionInspection
import com.lenovo.drj.kotlin.inspections.security.UnsafeDeserializationInspection

/**
 * Central catalog for built-in inspections.
 */
object RuleCatalog {
    val builtInInspectionClasses: List<Class<out AbstractDrjInspection>> = listOf(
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
        NamingConventionInspection::class.java
    )

    fun descriptors(): List<RuleDescriptor> = builtInInspectionClasses.map { RuleDescriptor.fromInspection(it) }
}
