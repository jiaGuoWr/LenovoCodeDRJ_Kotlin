package com.lenovo.drj.kotlin.framework.docs

import com.lenovo.drj.kotlin.framework.model.RuleMetadata
import com.lenovo.drj.kotlin.framework.registry.RuleRegistry
import com.lenovo.drj.kotlin.inspections.RuleCategory

/**
 * Generates documentation from rule metadata.
 * Supports Markdown and HTML output formats.
 */
class DocumentationGenerator(private val registry: RuleRegistry) {

    /**
     * Generates a README.md style documentation.
     */
    fun generateReadme(): String {
        val sb = StringBuilder()

        sb.appendLine("# DRJ Kotlin Analyzer Rules")
        sb.appendLine()
        sb.appendLine("> Auto-generated documentation for all inspection rules.")
        sb.appendLine()
        sb.appendLine("## Overview")
        sb.appendLine()

        // Statistics
        val allRules = registry.getAllRules()
        val byCategory = allRules.groupBy { it.category }

        sb.appendLine("Total rules: **${allRules.size}**")
        sb.appendLine()
        sb.appendLine("| Category | Count |")
        sb.appendLine("|----------|-------|")
        RuleCategory.entries.forEach { category ->
            val count = byCategory[category]?.size ?: 0
            if (count > 0) {
                sb.appendLine("| ${category.displayName} | $count |")
            }
        }
        sb.appendLine()

        // Rules by category
        RuleCategory.entries.forEach { category ->
            val rules = byCategory[category]
            if (!rules.isNullOrEmpty()) {
                sb.appendLine("## ${category.displayName}")
                sb.appendLine()
                sb.appendLine("| ID | Severity | Tags |")
                sb.appendLine("|----|----------|------|")
                rules.sortedBy { it.id }.forEach { rule ->
                    val tags = if (rule.tags.isNotEmpty()) rule.tags.joinToString(", ") else "-"
                    sb.appendLine("| ${rule.id} | ${rule.severity} | $tags |")
                }
                sb.appendLine()

                // Detailed descriptions
                rules.sortedBy { it.id }.forEach { rule ->
                    sb.appendRuleDetails(rule)
                }
            }
        }

        return sb.toString()
    }

    /**
     * Generates HTML documentation.
     */
    fun generateHtml(): String {
        val sb = StringBuilder()

        sb.appendLine("<!DOCTYPE html>")
        sb.appendLine("<html>")
        sb.appendLine("<head>")
        sb.appendLine("    <title>DRJ Kotlin Analyzer Rules</title>")
        sb.appendLine("    <style>")
        sb.appendLine("        body { font-family: Arial, sans-serif; max-width: 1200px; margin: 0 auto; padding: 20px; }")
        sb.appendLine("        h1 { color: #333; }")
        sb.appendLine("        h2 { color: #666; border-bottom: 2px solid #eee; padding-bottom: 10px; }")
        sb.appendLine("        table { border-collapse: collapse; width: 100%; margin: 20px 0; }")
        sb.appendLine("        th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }")
        sb.appendLine("        th { background-color: #f5f5f5; }")
        sb.appendLine("        .rule-box { background: #f9f9f9; border-left: 4px solid #007acc; padding: 15px; margin: 20px 0; }")
        sb.appendLine("        .example { background: #f5f5f5; padding: 10px; margin: 10px 0; border-radius: 4px; }")
        sb.appendLine("        .bad { border-left: 4px solid #d32f2f; }")
        sb.appendLine("        .good { border-left: 4px solid #388e3c; }")
        sb.appendLine("        pre { margin: 0; overflow-x: auto; }")
        sb.appendLine("    </style>")
        sb.appendLine("</head>")
        sb.appendLine("<body>")
        sb.appendLine("    <h1>DRJ Kotlin Analyzer Rules</h1>")
        sb.appendLine("    <p>Auto-generated documentation for all inspection rules.</p>")

        val allRules = registry.getAllRules()
        val byCategory = allRules.groupBy { it.category }

        // Table of contents
        sb.appendLine("    <h2>Categories</h2>")
        sb.appendLine("    <ul>")
        RuleCategory.entries.forEach { category ->
            if (byCategory[category]?.isNotEmpty() == true) {
                sb.appendLine("        <li><a href=\"#${category.name.lowercase()}\">${category.displayName}</a></li>")
            }
        }
        sb.appendLine("    </ul>")

        // Rules by category
        RuleCategory.entries.forEach { category ->
            val rules = byCategory[category]
            if (!rules.isNullOrEmpty()) {
                sb.appendLine("    <h2 id=\"${category.name.lowercase()}\">${category.displayName}</h2>")
                rules.sortedBy { it.id }.forEach { rule ->
                    sb.appendRuleHtml(rule)
                }
            }
        }

        sb.appendLine("</body>")
        sb.appendLine("</html>")

        return sb.toString()
    }

    private fun StringBuilder.appendRuleDetails(rule: RuleMetadata) {
        appendLine("### ${rule.id}")
        appendLine()
        appendLine("**Severity:** ${rule.severity}")
        appendLine()

        if (rule.tags.isNotEmpty()) {
            appendLine("**Tags:** ${rule.tags.joinToString(", ")}")
            appendLine()
        }

        if (rule.badExample.isNotBlank()) {
            appendLine("**❌ Problematic Code:**")
            appendLine("```kotlin")
            appendLine(rule.badExample.trimIndent())
            appendLine("```")
            appendLine()
        }

        if (rule.goodExample.isNotBlank()) {
            appendLine("**✅ Recommended Code:**")
            appendLine("```kotlin")
            appendLine(rule.goodExample.trimIndent())
            appendLine("```")
            appendLine()
        }

        appendLine("---")
        appendLine()
    }

    private fun StringBuilder.appendRuleHtml(rule: RuleMetadata) {
        appendLine("    <div class=\"rule-box\">")
        appendLine("        <h3>${rule.id}</h3>")
        appendLine("        <p><strong>Severity:</strong> ${rule.severity}</p>")

        if (rule.tags.isNotEmpty()) {
            appendLine("        <p><strong>Tags:</strong> ${rule.tags.joinToString(", ")}</p>")
        }

        if (rule.badExample.isNotBlank()) {
            appendLine("        <div class=\"example bad\">")
            appendLine("            <p><strong>❌ Problematic Code:</strong></p>")
            appendLine("            <pre><code>${escapeHtml(rule.badExample.trimIndent())}</code></pre>")
            appendLine("        </div>")
        }

        if (rule.goodExample.isNotBlank()) {
            appendLine("        <div class=\"example good\">")
            appendLine("            <p><strong>✅ Recommended Code:</strong></p>")
            appendLine("            <pre><code>${escapeHtml(rule.goodExample.trimIndent())}</code></pre>")
            appendLine("        </div>")
        }

        appendLine("    </div>")
    }

    private fun escapeHtml(text: String): String {
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
    }
}
