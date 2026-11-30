package com.corbettcode.yakmpwa.current.data

import com.corbettcode.yakmpwa.core.network.lenientJson
import com.corbettcode.yakmpwa.core.network.sharedHttpClient
import com.corbettcode.yakmpwa.core.weather.Location
import com.corbettcode.yakmpwa.current.domain.LocationSearchRepository
import com.corbettcode.yakmpwa.current.domain.SearchLocationsUseCase
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.serialization.Serializable

@Serializable
internal data class GeocodingResponseDto(
    // Open-Meteo omits the field entirely when nothing matches.
    val results: List<GeocodingResultDto> = emptyList()
)

@Serializable
internal data class GeocodingResultDto(
    val name: String
    , val latitude: Double
    , val longitude: Double
    , val admin1: String? = null
    , val country: String? = null
)

internal fun GeocodingResultDto.toDomain(): Location = Location(
    name = listOfNotNull(name, admin1?.takeIf { it != name }, country).joinToString(", ")
    , latitude = latitude
    , longitude = longitude
)

class OpenMeteoGeocodingRepository(
    private val client: HttpClient = sharedHttpClient
) : LocationSearchRepository {
    override suspend fun search(
        query: String
    ): List<Location> {
        if (query.length < SearchLocationsUseCase.MIN_QUERY_LENGTH) return emptyList()
        val response = client.get(SEARCH_URL) {
            parameter("name", query)
            parameter("count", MAX_RESULTS)
            parameter("language", "en")
            parameter("format", "json")
        }
        val body = response.bodyAsText()
        check(response.status.isSuccess()) {
            "Open-Meteo geocoding failed (${response.status.value}): $body"
        }
        return lenientJson
            .decodeFromString<GeocodingResponseDto>(body)
            .results
            .map { it.toDomain() }
    }

    companion object {
        private const val SEARCH_URL = "https://geocoding-api.open-meteo.com/v1/search"
        private const val MAX_RESULTS = 10
    }
}
