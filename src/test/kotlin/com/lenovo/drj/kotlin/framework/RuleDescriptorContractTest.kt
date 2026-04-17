package com.lenovo.drj.kotlin.framework

import com.lenovo.drj.kotlin.framework.model.RuleNaming
import com.lenovo.drj.kotlin.framework.registry.RuleCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.util.Properties
import javax.xml.parsers.DocumentBuilderFactory

class RuleDescriptorContractTest {

    @Test
    fun `rule naming is deterministic`() {
        RuleCatalog.descriptors().forEach { descriptor ->
            assertEquals(RuleNaming.shortName(descriptor.id), descriptor.shortName)
            assertEquals(RuleNaming.displayNameKey(descriptor.id), descriptor.displayNameKey)
            assertTrue(descriptor.descriptionKey.isNotBlank())
        }
    }

    @Test
    fun `plugin xml is aligned with descriptors`() {
        val pluginNodes = parsePluginInspectionNodes().associateBy { it.implementationClass }
        val descriptors = RuleCatalog.descriptors()

        descriptors.forEach { descriptor ->
            val node = pluginNodes[descriptor.implementationClass.name]
            assertTrue("Missing localInspection for ${descriptor.id}", node != null)
            assertEquals(descriptor.shortName, node!!.shortName)
            assertEquals(descriptor.displayNameKey, node.nameKey)
        }
    }

    @Test
    fun `bundle contains all descriptor keys`() {
        val props = loadInspectionBundle()
        RuleCatalog.descriptors().forEach { descriptor ->
            assertTrue("Missing key: ${descriptor.displayNameKey}", props.containsKey(descriptor.displayNameKey))
            assertTrue("Missing key: ${descriptor.descriptionKey}", props.containsKey(descriptor.descriptionKey))
        }
    }

    private fun loadInspectionBundle(): Properties {
        val props = Properties()
        val stream = javaClass.classLoader.getResourceAsStream("messages/InspectionBundle.properties")
            ?: error("messages/InspectionBundle.properties not found")
        stream.use { props.load(it) }
        return props
    }

    private fun parsePluginInspectionNodes(): List<PluginInspectionNode> {
        val stream = javaClass.classLoader.getResourceAsStream("META-INF/plugin.xml")
            ?: error("META-INF/plugin.xml not found")
        val doc = stream.use { DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(it) }
        val list = doc.getElementsByTagName("localInspection")
        val nodes = mutableListOf<PluginInspectionNode>()
        for (i in 0 until list.length) {
            val element = list.item(i) as? Element ?: continue
            nodes += PluginInspectionNode(
                shortName = element.getAttribute("shortName"),
                nameKey = element.getAttribute("key"),
                implementationClass = element.getAttribute("implementationClass")
            )
        }
        return nodes
    }

    private data class PluginInspectionNode(
        val shortName: String,
        val nameKey: String,
        val implementationClass: String
    )
}
