package com.corbettcode.yakmpwa.current.data

import com.corbettcode.yakmpwa.core.network.lenientJson
import com.corbettcode.yakmpwa.core.network.sharedHttpClient
import com.corbettcode.yakmpwa.core.weather.Location
import com.corbettcode.yakmpwa.core.weather.UnitSystem
import com.corbettcode.yakmpwa.current.domain.CurrentWeather
import com.corbettcode.yakmpwa.current.domain.CurrentWeatherRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess

class OpenMeteoCurrentWeatherRepository(
    private val client: HttpClient = sharedHttpClient
) : CurrentWeatherRepository {
    override suspend fun current(
        location: Location
        , units: UnitSystem
    ): CurrentWeather {
        val response = client.get(FORECAST_URL) {
            parameter("latitude", location.latitude)
            parameter("longitude", location.longitude)
            parameter("current", CURRENT_FIELDS)
            parameter("hourly", HOURLY_FIELDS)
            parameter("daily", DAILY_FIELDS)
            parameter("forecast_days", FORECAST_DAYS)
            // "auto" makes every `time` and the daily values follow the location's local day, not UTC.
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
            .decodeFromString<OpenMeteoForecastDto>(body)
            .toDomain(location, units)
    }

    companion object {
        private const val FORECAST_URL = "https://api.open-meteo.com/v1/forecast"
        private const val CURRENT_FIELDS = "temperature_2m,apparent_temperature,relative_humidity_2m,is_day," +
            "precipitation,weather_code,cloud_cover,surface_pressure,wind_speed_10m,wind_direction_10m,wind_gusts_10m"
        private const val HOURLY_FIELDS = "temperature_2m,weather_code,is_day,precipitation_probability"
        private const val DAILY_FIELDS = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max," +
            "sunrise,sunset"
        private const val FORECAST_DAYS = 7
    }
}
