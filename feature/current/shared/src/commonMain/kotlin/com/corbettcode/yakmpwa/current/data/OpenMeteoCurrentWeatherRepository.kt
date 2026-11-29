package com.corbettcode.yakmpwa.current.data

import com.corbettcode.yakmpwa.current.domain.CurrentWeather
import com.corbettcode.yakmpwa.current.domain.CurrentWeatherRepository
import com.corbettcode.yakmpwa.current.domain.Location
import com.corbettcode.yakmpwa.current.domain.UnitSystem
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json

class OpenMeteoCurrentWeatherRepository(
    private val client: HttpClient = HttpClient()
) : CurrentWeatherRepository {
    override suspend fun current(
        location: Location
        , units: UnitSystem
    ): CurrentWeather {
        val response = client.get(FORECAST_URL) {
            parameter("latitude", location.latitude)
            parameter("longitude", location.longitude)
            parameter("current", CURRENT_FIELDS)
            parameter("daily", DAILY_FIELDS)
            parameter("forecast_days", 1)
            // "auto" makes `time` and the daily high/low follow the location's local day, not UTC.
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
        return json
            .decodeFromString<OpenMeteoForecastDto>(body)
            .toDomain(location, units)
    }

    companion object {
        private const val FORECAST_URL = "https://api.open-meteo.com/v1/forecast"
        private const val CURRENT_FIELDS = "temperature_2m,apparent_temperature,relative_humidity_2m,is_day," +
            "precipitation,weather_code,cloud_cover,surface_pressure,wind_speed_10m,wind_direction_10m,wind_gusts_10m"
        private const val DAILY_FIELDS = "temperature_2m_max,temperature_2m_min"

        internal val json = Json { ignoreUnknownKeys = true }
    }
}
