package com.lenovo.drj.kotlin.settings

import com.intellij.openapi.options.Configurable
import com.intellij.openapi.project.Project
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextArea
import com.intellij.util.ui.FormBuilder
import javax.swing.JComponent
import javax.swing.JPanel
import javax.swing.JScrollPane

/**
 * Settings UI for DRJ Kotlin Analyzer configuration.
 */
class DrjSettingsConfigurable(private val project: Project) : Configurable {
    
    private var mainPanel: JPanel? = null
    private var sensitivePatternArea: JBTextArea? = null
    private var closeableTypesArea: JBTextArea? = null
    private var allowChineseInTestsCheckbox: JBCheckBox? = null
    private var strictNamingCheckbox: JBCheckBox? = null
    
    override fun getDisplayName(): String = "Lenovo DRJ Kotlin Analyzer"
    
    override fun createComponent(): JComponent {
        sensitivePatternArea = JBTextArea(5, 40).apply {
            lineWrap = true
            wrapStyleWord = true
        }
        
        closeableTypesArea = JBTextArea(5, 40).apply {
            lineWrap = true
            wrapStyleWord = true
        }
        
        allowChineseInTestsCheckbox = JBCheckBox("Allow Chinese comments in test files")
        strictNamingCheckbox = JBCheckBox("Enable strict naming convention checks")
        
        mainPanel = FormBuilder.createFormBuilder()
            .addLabeledComponent(
                JBLabel("Sensitive variable patterns (one per line):"),
                JScrollPane(sensitivePatternArea),
                1,
                false
            )
            .addLabeledComponent(
                JBLabel("Closeable types to check (one per line):"),
                JScrollPane(closeableTypesArea),
                1,
                false
            )
            .addComponent(allowChineseInTestsCheckbox!!)
            .addComponent(strictNamingCheckbox!!)
            .addComponentFillVertically(JPanel(), 0)
            .panel
        
        return mainPanel!!
    }
    
    override fun isModified(): Boolean {
        val settings = DrjInspectionSettings.getInstance(project)
        
        val currentPatterns = sensitivePatternArea?.text?.lines()?.filter { it.isNotBlank() } ?: emptyList()
        val currentTypes = closeableTypesArea?.text?.lines()?.filter { it.isNotBlank() } ?: emptyList()
        
        return currentPatterns != settings.sensitiveVariablePatterns ||
               currentTypes != settings.closeableTypes ||
               allowChineseInTestsCheckbox?.isSelected != settings.allowChineseInTestFiles ||
               strictNamingCheckbox?.isSelected != settings.strictNamingConvention
    }
    
    override fun apply() {
        val settings = DrjInspectionSettings.getInstance(project)
        
        settings.sensitiveVariablePatterns = sensitivePatternArea?.text
            ?.lines()
            ?.filter { it.isNotBlank() }
            ?.toMutableList() ?: mutableListOf()
        
        settings.closeableTypes = closeableTypesArea?.text
            ?.lines()
            ?.filter { it.isNotBlank() }
            ?.toMutableList() ?: mutableListOf()
        
        settings.allowChineseInTestFiles = allowChineseInTestsCheckbox?.isSelected ?: true
        settings.strictNamingConvention = strictNamingCheckbox?.isSelected ?: false
    }
    
    override fun reset() {
        val settings = DrjInspectionSettings.getInstance(project)
        
        sensitivePatternArea?.text = settings.sensitiveVariablePatterns.joinToString("\n")
        closeableTypesArea?.text = settings.closeableTypes.joinToString("\n")
        allowChineseInTestsCheckbox?.isSelected = settings.allowChineseInTestFiles
        strictNamingCheckbox?.isSelected = settings.strictNamingConvention
    }
    
    override fun disposeUIResources() {
        mainPanel = null
        sensitivePatternArea = null
        closeableTypesArea = null
        allowChineseInTestsCheckbox = null
        strictNamingCheckbox = null
    }
}
