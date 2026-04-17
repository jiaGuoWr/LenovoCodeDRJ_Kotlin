package com.lenovo.drj.kotlin.framework.docs

import com.lenovo.drj.kotlin.framework.registry.RuleRegistry
import java.io.File

/**
 * Command-line tool for generating documentation.
 * Usage: java -cp ... DocsGeneratorMain [output-dir]
 */
object DocsGeneratorMain {

    @JvmStatic
    fun main(args: Array<String>) {
        val outputDir = args.getOrElse(0) { "docs/generated" }

        println("DRJ Kotlin Analyzer - Documentation Generator")
        println("Output directory: $outputDir")
        println()

        val registry = RuleRegistry.getInstance()
        registry.registerBuiltInRules()

        val generator = DocumentationGenerator(registry)
        val dir = File(outputDir)
        dir.mkdirs()

        // Generate README
        val readmeFile = File(dir, "RULES.md")
        readmeFile.writeText(generator.generateReadme())
        println("Generated: ${readmeFile.absolutePath}")

        // Generate HTML
        val htmlFile = File(dir, "rules.html")
        htmlFile.writeText(generator.generateHtml())
        println("Generated: ${htmlFile.absolutePath}")

        // Print summary
        val allRules = registry.getAllRules()
        println()
        println("Summary:")
        println("  Total rules: ${allRules.size}")
        allRules.groupBy { it.category }
            .toSortedMap()
            .forEach { (category, rules) ->
                println("  - ${category.displayName}: ${rules.size} rules")
            }
    }
}
