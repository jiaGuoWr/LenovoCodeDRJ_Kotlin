package com.lenovo.drj.kotlin.framework.config

import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.lenovo.drj.kotlin.framework.annotation.Severity
import org.yaml.snakeyaml.Yaml
import java.io.File
import java.io.InputStream

/**
 * Loads DRJ configuration from YAML files.
 * Supports .drj.yml and .drj.yaml files.
 */
class YamlConfigurationLoader : ConfigurationLoader {

    companion object {
        const val CONFIG_FILE_NAME = ".drj.yml"
        const val CONFIG_FILE_NAME_ALT = ".drj.yaml"
    }

    private val yaml = Yaml()

    override fun load(project: Project): DrjConfiguration? {
        val baseDir = project.basePath ?: return null
        return loadFromDirectory(File(baseDir))
    }

    override fun loadFromFile(file: VirtualFile): DrjConfiguration? {
        if (!file.exists() || file.isDirectory) {
            return null
        }
        return try {
            file.inputStream.use { loadFromStream(it) }
        } catch (e: Exception) {
            System.err.println("Failed to load config from ${file.path}: ${e.message}")
            null
        }
    }

    /**
     * Loads configuration from a directory, looking for .drj.yml or .drj.yaml files.
     */
    fun loadFromDirectory(dir: File): DrjConfiguration? {
        val configFile = File(dir, CONFIG_FILE_NAME).takeIf { it.exists() }
            ?: File(dir, CONFIG_FILE_NAME_ALT).takeIf { it.exists() }
            ?: return null

        return try {
            configFile.inputStream().use { loadFromStream(it) }
        } catch (e: Exception) {
            System.err.println("Failed to load config from ${configFile.absolutePath}: ${e.message}")
            null
        }
    }

    /**
     * Loads configuration from a string (useful for testing).
     */
    fun loadFromString(content: String): DrjConfiguration? {
        return try {
            val map = yaml.load<Map<String, Any?>>(content)
            parseConfiguration(map)
        } catch (e: Exception) {
            System.err.println("Failed to parse config: ${e.message}")
            null
        }
    }

    private fun loadFromStream(stream: InputStream): DrjConfiguration? {
        val map = yaml.load<Map<String, Any?>>(stream)
        return parseConfiguration(map)
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseConfiguration(map: Map<String, Any?>): DrjConfiguration {
        val version = map["version"] as? String ?: "1.0"
        val globalMap = map["global"] as? Map<String, Any?>
        val rulesMap = map["rules"] as? Map<String, Any?>

        val global = parseGlobalSettings(globalMap)
        val rules = rulesMap?.mapValues { (_, value) ->
            parseRuleConfiguration(value as? Map<String, Any?>)
        } ?: emptyMap()

        return DrjConfiguration(global = global, rules = rules)
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseGlobalSettings(map: Map<String, Any?>?): GlobalSettings {
        if (map == null) return GlobalSettings()

        return GlobalSettings(
            allowChineseInTestFiles = map["allowChineseInTestFiles"] as? Boolean ?: true,
            sensitiveVariablePatterns = (map["sensitiveVariablePatterns"] as? List<String>) ?: GlobalSettings.DEFAULT_SENSITIVE_PATTERNS,
            closeableTypes = (map["closeableTypes"] as? List<String>) ?: GlobalSettings.DEFAULT_CLOSEABLE_TYPES,
            strictNamingConvention = map["strictNamingConvention"] as? Boolean ?: false,
            strictSecurityMode = map["strictSecurityMode"] as? Boolean ?: false
        )
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseRuleConfiguration(map: Map<String, Any?>?): RuleConfiguration {
        if (map == null) return RuleConfiguration()

        return RuleConfiguration(
            enabled = map["enabled"] as? Boolean,
            severity = (map["severity"] as? String)?.let { parseSeverity(it) },
            customPatterns = (map["customPatterns"] as? List<String>) ?: emptyList(),
            options = (map["options"] as? Map<String, Any?>)?.filterValues { it != null }?.mapValues { it.value!! } ?: emptyMap()
        )
    }

    private fun parseSeverity(value: String): Severity? {
        return try {
            Severity.valueOf(value.uppercase())
        } catch (e: IllegalArgumentException) {
            null
        }
    }
}

/**
 * Interface for configuration loaders.
 */
interface ConfigurationLoader {
    /**
     * Loads configuration for a project.
     */
    fun load(project: Project): DrjConfiguration?

    /**
     * Loads configuration from a virtual file.
     */
    fun loadFromFile(file: VirtualFile): DrjConfiguration?
}
