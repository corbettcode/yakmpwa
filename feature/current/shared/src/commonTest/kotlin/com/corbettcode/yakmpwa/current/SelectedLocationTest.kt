package com.corbettcode.yakmpwa.current

import com.corbettcode.yakmpwa.core.storage.PreferenceStore
import com.corbettcode.yakmpwa.current.data.GeocodingResponseDto
import com.corbettcode.yakmpwa.current.data.PreferenceSelectedLocationRepository
import com.corbettcode.yakmpwa.current.data.lenientJson
import com.corbettcode.yakmpwa.current.data.toDomain
import com.corbettcode.yakmpwa.current.domain.Location
import com.corbettcode.yakmpwa.current.domain.SelectedLocation
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

private class InMemoryPreferenceStore : PreferenceStore {
    val values = mutableMapOf<String, String>()

    override fun get(
        key: String
    ): String? = values[key]

    override fun put(
        key: String
        , value: String
    ) {
        values[key] = value
    }

    override fun remove(
        key: String
    ) {
        values.remove(key)
    }
}

private val BERLIN = Location("Berlin, Germany", 52.52437, 13.41053)

class SelectedLocationTest : StringSpec({
    "falls back to the default location when nothing is saved" {
        SelectedLocation(PreferenceSelectedLocationRepository(InMemoryPreferenceStore()))
            .current() shouldBe Location.DEFAULT
    }

    "remembers the selected location across instances" {
        val store = InMemoryPreferenceStore()
        SelectedLocation(PreferenceSelectedLocationRepository(store)).select(BERLIN)

        SelectedLocation(PreferenceSelectedLocationRepository(store)).current() shouldBe BERLIN
    }

    "ignores an unreadable saved value" {
        val store = InMemoryPreferenceStore()
        store.put(PreferenceSelectedLocationRepository.KEY, "not json")

        SelectedLocation(PreferenceSelectedLocationRepository(store)).current() shouldBe Location.DEFAULT
    }

    "reset forgets the saved location" {
        val store = InMemoryPreferenceStore()
        val selected = SelectedLocation(PreferenceSelectedLocationRepository(store))
        selected.select(BERLIN)

        selected.resetToDefault() shouldBe Location.DEFAULT
        store.values.keys.shouldBeEmpty()
    }

    "builds a readable name from a geocoding result" {
        val response = lenientJson.decodeFromString<GeocodingResponseDto>(
            """
            {"results": [
              {"id": 2950159, "name": "Berlin", "latitude": 52.52437, "longitude": 13.41053,
               "admin1": "Land Berlin", "country": "Germany", "country_code": "DE"},
              {"id": 1, "name": "Paris", "latitude": 48.85, "longitude": 2.35,
               "admin1": "Paris", "country": "France"}
            ]}
            """
        )

        response.results.map { it.toDomain().name } shouldBe listOf(
            "Berlin, Land Berlin, Germany"
            , "Paris, France"
        )
    }

    "treats a geocoding response without results as no matches" {
        lenientJson
            .decodeFromString<GeocodingResponseDto>("""{"generationtime_ms": 0.5}""")
            .results
            .shouldBeEmpty()
    }
})
