package com.corbettcode.yakmpwa.core.storage

/** Small string key/value persistence that survives app restarts. */
interface PreferenceStore {
    fun get(
        key: String
    ): String?

    fun put(
        key: String
        , value: String
    )

    fun remove(
        key: String
    )
}

/** The platform's natural store: a browser cookie on web, native preferences elsewhere. */
expect fun platformPreferenceStore(): PreferenceStore
