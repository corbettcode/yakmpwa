package com.corbettcode.yakmpwa.core.storage

import java.util.prefs.Preferences

private object JvmPreferenceStore : PreferenceStore {
    private val node = Preferences
        .userRoot()
        .node("com/corbettcode/yakmpwa")

    override fun get(
        key: String
    ): String? = node.get(key, null)

    override fun put(
        key: String
        , value: String
    ) {
        node.put(key, value)
        node.flush()
    }

    override fun remove(
        key: String
    ) {
        node.remove(key)
        node.flush()
    }
}

actual fun platformPreferenceStore(): PreferenceStore = JvmPreferenceStore
