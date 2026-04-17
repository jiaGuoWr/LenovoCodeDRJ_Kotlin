package com.lenovo.drj.kotlin.utils

import java.text.MessageFormat
import java.util.ResourceBundle

private const val BUNDLE = "messages.InspectionBundle"

object InspectionBundle {
    private val bundle = ResourceBundle.getBundle(BUNDLE)

    @JvmStatic
    fun message(key: String, vararg params: Any): String {
        val pattern = bundle.getString(key)
        return if (params.isEmpty()) pattern else MessageFormat.format(pattern, *params)
    }

    @JvmStatic
    fun messagePointer(key: String, vararg params: Any): () -> String {
        return { message(key, *params) }
    }
}
