package com.corbettcode.yakmpwa.current.data

import com.corbettcode.yakmpwa.core.storage.PreferenceStore
import com.corbettcode.yakmpwa.core.storage.platformPreferenceStore
import com.corbettcode.yakmpwa.current.domain.Location
import com.corbettcode.yakmpwa.current.domain.SelectedLocationRepository
import kotlinx.serialization.Serializable

@Serializable
internal data class StoredLocationDto(
    val name: String
    , val latitude: Double
    , val longitude: Double
)

/** Persists the choice as JSON under one key; on web that key is a cookie. */
class PreferenceSelectedLocationRepository(
    private val store: PreferenceStore = platformPreferenceStore()
) : SelectedLocationRepository {
    override fun load(): Location? = store
        .get(KEY)
        ?.let { stored ->
            runCatching {
                lenientJson.decodeFromString<StoredLocationDto>(stored)
            }.getOrNull()
        }
        ?.let {
            Location(it.name, it.latitude, it.longitude)
        }

    override fun save(
        location: Location
    ) = store.put(
        KEY
        , lenientJson.encodeToString(
            StoredLocationDto(location.name, location.latitude, location.longitude)
        )
    )

    override fun clear() = store.remove(KEY)

    companion object {
        const val KEY = "yakmpwa_location"
    }
}
