package com.lenovo.drj.kotlin.settings

import com.intellij.openapi.components.*
import com.intellij.util.xmlb.XmlSerializerUtil

/**
 * Persistent settings for DRJ Kotlin inspections.
 * Settings are stored per-project.
 */
@State(
    name = "DrjKotlinInspectionSettings",
    storages = [Storage("drj-kotlin-inspections.xml")]
)
@Service(Service.Level.PROJECT)
class DrjInspectionSettings : PersistentStateComponent<DrjInspectionSettings.State> {
    
    private var myState = State()
    
    class State {
        var sensitiveVariablePatterns: MutableList<String> = mutableListOf(
            "password", "passwd", "pwd", "secret", "apikey", "api_key",
            "token", "accesstoken", "privatekey", "secretkey", "credential"
        )
        
        var closeableTypes: MutableList<String> = mutableListOf(
            "FileInputStream", "FileOutputStream", "FileReader", "FileWriter",
            "BufferedReader", "BufferedWriter", "Socket", "Connection"
        )
        
        var allowChineseInTestFiles: Boolean = true
        
        var strictNamingConvention: Boolean = false
    }
    
    override fun getState(): State = myState
    
    override fun loadState(state: State) {
        XmlSerializerUtil.copyBean(state, myState)
    }
    
    var sensitiveVariablePatterns: MutableList<String>
        get() = myState.sensitiveVariablePatterns
        set(value) { myState.sensitiveVariablePatterns = value }
    
    var closeableTypes: MutableList<String>
        get() = myState.closeableTypes
        set(value) { myState.closeableTypes = value }
    
    var allowChineseInTestFiles: Boolean
        get() = myState.allowChineseInTestFiles
        set(value) { myState.allowChineseInTestFiles = value }
    
    var strictNamingConvention: Boolean
        get() = myState.strictNamingConvention
        set(value) { myState.strictNamingConvention = value }
    
    companion object {
        fun getInstance(project: com.intellij.openapi.project.Project): DrjInspectionSettings {
            return project.getService(DrjInspectionSettings::class.java)
        }
    }
}
