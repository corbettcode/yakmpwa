package com.corbettcode.yakmpwa.core.storage

import platform.Foundation.NSUserDefaults

private object IosPreferenceStore : PreferenceStore {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun get(
        key: String
    ): String? = defaults.stringForKey(key)

    override fun put(
        key: String
        , value: String
    ) = defaults.setObject(value, key)

    override fun remove(
        key: String
    ) = defaults.removeObjectForKey(key)
}

actual fun platformPreferenceStore(): PreferenceStore = IosPreferenceStore
