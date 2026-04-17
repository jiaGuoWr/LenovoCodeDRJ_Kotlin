package com.lenovo.drj.kotlin.framework.config

import com.lenovo.drj.kotlin.framework.annotation.Severity

/**
 * Effective runtime configuration for one inspection rule.
 */
data class InspectionRuntimeContext(
    val ruleId: String,
    val enabled: Boolean,
    val severity: Severity,
    val globalSettings: GlobalSettings,
    val ruleConfiguration: RuleConfiguration
)
