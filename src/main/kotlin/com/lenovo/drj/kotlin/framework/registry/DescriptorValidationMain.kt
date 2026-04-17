package com.lenovo.drj.kotlin.framework.registry

import com.lenovo.drj.kotlin.framework.annotation.Severity
import com.lenovo.drj.kotlin.framework.model.RuleDescriptor
import org.w3c.dom.Element
import java.nio.file.Files
import java.nio.file.Path
import java.util.Properties
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Build-time contract validation between rule descriptors and plugin.xml/resource bundle entries.
 */
object DescriptorValidationMain {
    @JvmStatic
    fun main(args: Array<String>) {
        val root = Path.of(System.getProperty("user.dir"))
        val pluginXml = root.resolve("src/main/resources/META-INF/plugin.xml")
        val bundleFile = root.resolve("src/main/resources/messages/InspectionBundle.properties")

        require(Files.exists(pluginXml)) { "plugin.xml not found: $pluginXml" }
        require(Files.exists(bundleFile)) { "Inspection bundle not found: $bundleFile" }

        val descriptors = RuleCatalog.descriptors()
        val inspectionNodes = readPluginInspectionNodes(pluginXml)
        val bundleKeys = loadBundleKeys(bundleFile)

        val errors = mutableListOf<String>()
        val pluginClasses = inspectionNodes.map { it.implementationClass }.toSet()
        val descriptorClasses = descriptors.map { it.implementationClass.name }.toSet()

        val missingInPlugin = descriptorClasses - pluginClasses
        if (missingInPlugin.isNotEmpty()) {
            errors += "Missing localInspection declarations for classes: ${missingInPlugin.sorted().joinToString()}"
        }

        val unknownInPlugin = pluginClasses - descriptorClasses
        if (unknownInPlugin.isNotEmpty()) {
            errors += "plugin.xml declares unknown inspection classes: ${unknownInPlugin.sorted().joinToString()}"
        }

        val pluginByClass = inspectionNodes.associateBy { it.implementationClass }
        descriptors.forEach { descriptor ->
            val node = pluginByClass[descriptor.implementationClass.name] ?: return@forEach
            validateNode(descriptor, node, bundleKeys, errors)
        }

        if (errors.isNotEmpty()) {
            val message = buildString {
                appendLine("Descriptor contract validation failed:")
                errors.forEach { appendLine("- $it") }
            }
            throw IllegalStateException(message)
        }

        println("Descriptor contract validation passed for ${descriptors.size} inspections.")
    }

    private fun validateNode(
        descriptor: RuleDescriptor,
        node: PluginInspectionNode,
        bundleKeys: Set<String>,
        errors: MutableList<String>
    ) {
        if (node.shortName != descriptor.shortName) {
            errors += "${descriptor.id}: shortName mismatch, plugin='${node.shortName}', expected='${descriptor.shortName}'"
        }
        if (node.nameKey != descriptor.displayNameKey) {
            errors += "${descriptor.id}: display key mismatch, plugin='${node.nameKey}', expected='${descriptor.displayNameKey}'"
        }
        if (!bundleKeys.contains(descriptor.displayNameKey)) {
            errors += "${descriptor.id}: missing bundle key '${descriptor.displayNameKey}'"
        }
        if (!bundleKeys.contains(descriptor.descriptionKey)) {
            errors += "${descriptor.id}: missing bundle key '${descriptor.descriptionKey}'"
        }
        if (node.level != expectedLevel(descriptor.severity)) {
            errors += "${descriptor.id}: level mismatch, plugin='${node.level}', expected='${expectedLevel(descriptor.severity)}'"
        }
    }

    private fun expectedLevel(severity: Severity): String = when (severity) {
        Severity.ERROR -> "ERROR"
        Severity.WARNING -> "WARNING"
        Severity.WEAK_WARNING -> "WEAK WARNING"
        Severity.INFORMATION -> "INFO"
    }

    private fun loadBundleKeys(path: Path): Set<String> {
        val properties = Properties()
        Files.newInputStream(path).use { properties.load(it) }
        return properties.stringPropertyNames()
    }

    private fun readPluginInspectionNodes(path: Path): List<PluginInspectionNode> {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(path.toFile())
        val nodes = document.getElementsByTagName("localInspection")
        val result = mutableListOf<PluginInspectionNode>()
        for (index in 0 until nodes.length) {
            val node = nodes.item(index) as? Element ?: continue
            result += PluginInspectionNode(
                shortName = node.getAttribute("shortName"),
                nameKey = node.getAttribute("key"),
                implementationClass = node.getAttribute("implementationClass"),
                level = node.getAttribute("level")
            )
        }
        return result
    }

    private data class PluginInspectionNode(
        val shortName: String,
        val nameKey: String,
        val implementationClass: String,
        val level: String
    )
}
