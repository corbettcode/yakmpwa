package com.corbettcode.yakmpwa.core.storage

import android.content.Context
import android.content.SharedPreferences

private var preferences: SharedPreferences? = null

/** Android has no global context; the activity must call this before the UI reads preferences. */
fun installPreferenceStore(
    context: Context
) {
    preferences = context
        .applicationContext
        .getSharedPreferences("yakmpwa", Context.MODE_PRIVATE)
}

private object AndroidPreferenceStore : PreferenceStore {
    private val prefs: SharedPreferences
        get() = checkNotNull(preferences) {
            "installPreferenceStore(context) was not called"
        }

    override fun get(
        key: String
    ): String? = prefs.getString(key, null)

    override fun put(
        key: String
        , value: String
    ) = prefs
        .edit()
        .putString(key, value)
        .apply()

    override fun remove(
        key: String
    ) = prefs
        .edit()
        .remove(key)
        .apply()
}

actual fun platformPreferenceStore(): PreferenceStore = AndroidPreferenceStore
