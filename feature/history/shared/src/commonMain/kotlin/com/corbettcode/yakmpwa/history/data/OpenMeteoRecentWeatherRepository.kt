package com.corbettcode.yakmpwa.history.data

import com.corbettcode.yakmpwa.core.network.lenientJson
import com.corbettcode.yakmpwa.core.network.sharedHttpClient
import com.corbettcode.yakmpwa.core.weather.Location
import com.corbettcode.yakmpwa.core.weather.UnitSystem
import com.corbettcode.yakmpwa.history.domain.RecentWeather
import com.corbettcode.yakmpwa.history.domain.RecentWeatherRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess

class OpenMeteoRecentWeatherRepository(
    private val client: HttpClient = sharedHttpClient
) : RecentWeatherRepository {
    override suspend fun recent(
        location: Location
        , units: UnitSystem
    ): RecentWeather {
        val response = client.get(FORECAST_URL) {
            parameter("latitude", location.latitude)
            parameter("longitude", location.longitude)
            parameter("daily", DAILY_FIELDS)
            parameter("past_days", PAST_DAYS)
            // Zero forecast days leaves only the past days: today is still in progress and belongs to the forecast.
            parameter("forecast_days", 0)
            parameter("timezone", "auto")
            if (units == UnitSystem.IMPERIAL) {
                parameter("temperature_unit", "fahrenheit")
                parameter("wind_speed_unit", "mph")
                parameter("precipitation_unit", "inch")
            }
        }
        val body = response.bodyAsText()
        check(response.status.isSuccess()) {
            "Open-Meteo request failed (${response.status.value}): $body"
        }
        return lenientJson
            .decodeFromString<OpenMeteoRecentDto>(body)
            .toDomain(location, units)
    }

    companion object {
        private const val FORECAST_URL = "https://api.open-meteo.com/v1/forecast"
        private const val DAILY_FIELDS = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum," +
            "wind_speed_10m_max"
        const val PAST_DAYS = 10
    }
}
