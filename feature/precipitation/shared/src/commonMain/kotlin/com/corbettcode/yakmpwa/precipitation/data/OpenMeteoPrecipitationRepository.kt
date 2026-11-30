package com.corbettcode.yakmpwa.precipitation.data

import com.corbettcode.yakmpwa.core.network.lenientJson
import com.corbettcode.yakmpwa.core.network.sharedHttpClient
import com.corbettcode.yakmpwa.precipitation.domain.GridSpec
import com.corbettcode.yakmpwa.precipitation.domain.PrecipitationGrid
import com.corbettcode.yakmpwa.precipitation.domain.PrecipitationRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess

class OpenMeteoPrecipitationRepository(
    private val client: HttpClient = sharedHttpClient
) : PrecipitationRepository {
    override suspend fun grid(
        spec: GridSpec
    ): PrecipitationGrid {
        val points = spec.points()
        // Open-Meteo pairs the n-th latitude with the n-th longitude, so the whole grid is a single request.
        val response = client.get(FORECAST_URL) {
            parameter("latitude", points.joinToString(",") { it.first.toString() })
            parameter("longitude", points.joinToString(",") { it.second.toString() })
            parameter("hourly", "precipitation")
            parameter("forecast_hours", FORECAST_HOURS)
            parameter("timezone", "auto")
        }
        val body = response.bodyAsText()
        check(response.status.isSuccess()) {
            "Open-Meteo request failed (${response.status.value}): $body"
        }
        return lenientJson
            .decodeFromString<List<PointForecastDto>>(body)
            .toDomain(spec)
    }

    companion object {
        private const val FORECAST_URL = "https://api.open-meteo.com/v1/forecast"
        const val FORECAST_HOURS = 24
    }
}
