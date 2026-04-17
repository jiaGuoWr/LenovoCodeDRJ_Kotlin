package com.lenovo.drj.kotlin.framework.config

import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.vfs.newvfs.BulkFileListener
import com.intellij.openapi.vfs.newvfs.events.VFileEvent
import com.intellij.openapi.vfs.newvfs.events.VFileContentChangeEvent
import com.intellij.openapi.vfs.newvfs.events.VFileCreateEvent
import com.intellij.openapi.vfs.newvfs.events.VFileDeleteEvent

/**
 * Listens for changes to .drj.yml configuration files and reloads settings automatically.
 */
class DrjConfigFileListener : BulkFileListener {

    companion object {
        private val CONFIG_FILE_NAMES = setOf(".drj.yml", ".drj.yaml")
    }

    override fun after(events: List<VFileEvent>) {
        val configChanged = events.any { event ->
            when (event) {
                is VFileContentChangeEvent -> isConfigFile(event.path)
                is VFileCreateEvent -> isConfigFile(event.path)
                is VFileDeleteEvent -> isConfigFile(event.path)
                else -> false
            }
        }

        if (configChanged) {
            reloadAllProjectConfigurations()
        }
    }

    private fun isConfigFile(path: String): Boolean {
        return CONFIG_FILE_NAMES.any { path.endsWith(it) }
    }

    private fun reloadAllProjectConfigurations() {
        val projects = ProjectManager.getInstance().openProjects
        projects.forEach { project ->
            try {
                val manager = ConfigurationManager.getInstance(project)
                manager.reloadConfiguration()
            } catch (e: Exception) {
                // Project might not have ConfigurationManager service yet
            }
        }
    }
}
