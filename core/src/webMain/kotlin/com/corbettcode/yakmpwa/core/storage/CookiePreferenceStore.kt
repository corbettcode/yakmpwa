package com.corbettcode.yakmpwa.core.storage

private external interface Document {
    var cookie: String
}

private external val document: Document

private external fun encodeURIComponent(
    value: String
): String

private external fun decodeURIComponent(
    value: String
): String

private const val ONE_YEAR_SECONDS = 365 * 24 * 60 * 60

/** Stores each key as a first-party cookie for the whole site. */
private object CookiePreferenceStore : PreferenceStore {
    override fun get(
        key: String
    ): String? {
        val name = encodeURIComponent(key)
        return document.cookie
            .split(";")
            .map { it.trim() }
            .firstOrNull { it.startsWith("$name=") }
            ?.substringAfter('=')
            ?.let(::decodeURIComponent)
    }

    override fun put(
        key: String
        , value: String
    ) = write(key, encodeURIComponent(value), ONE_YEAR_SECONDS)

    override fun remove(
        key: String
    ) = write(key, "", 0)

    private fun write(
        key: String
        , encodedValue: String
        , maxAgeSeconds: Int
    ) {
        document.cookie = "${encodeURIComponent(key)}=$encodedValue; max-age=$maxAgeSeconds; path=/; SameSite=Lax"
    }
}

actual fun platformPreferenceStore(): PreferenceStore = CookiePreferenceStore
