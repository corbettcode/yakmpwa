package com.corbettcode.yakmpwa.current

import com.corbettcode.yakmpwa.core.DomainError
import com.corbettcode.yakmpwa.current.data.lenientJson
import com.corbettcode.yakmpwa.current.data.OpenMeteoForecastDto
import com.corbettcode.yakmpwa.current.data.toDomain
import com.corbettcode.yakmpwa.current.domain.CurrentWeather
import com.corbettcode.yakmpwa.current.domain.CurrentWeatherRepository
import com.corbettcode.yakmpwa.current.domain.GetCurrentWeatherUseCase
import com.corbettcode.yakmpwa.current.domain.Location
import com.corbettcode.yakmpwa.current.domain.UnitSystem
import com.corbettcode.yakmpwa.current.domain.WeatherCondition
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/** 30 hourly slots from 08:00 on the 29th; the 13:00 temperature is missing, as Open-Meteo sometimes sends. */
private val SAMPLE_HOURS = (0 until 30).map { offset ->
    val hour = 8 + offset
    "2026-11-${29 + hour / 24}T${(hour % 24).toString().padStart(2, '0')}:00"
}

private val SAMPLE_RESPONSE = """
{
  "latitude": 40.71,
  "longitude": -74.0,
  "timezone": "America/New_York",
  "current": {
    "time": "2026-11-29T10:15",
    "interval": 900,
    "temperature_2m": 48.2,
    "apparent_temperature": 44.1,
    "relative_humidity_2m": 62,
    "is_day": 1,
    "precipitation": 0.0,
    "weather_code": 2,
    "cloud_cover": 45,
    "surface_pressure": 1016.3,
    "wind_speed_10m": 9.4,
    "wind_direction_10m": 300,
    "wind_gusts_10m": 18.1
  },
  "hourly": {
    "time": [${SAMPLE_HOURS.joinToString { "\"$it\"" }}],
    "temperature_2m": [${SAMPLE_HOURS.indices.joinToString { if (it == 5) "null" else "${40 + it}.0" }}],
    "weather_code": [${SAMPLE_HOURS.joinToString { "3" }}],
    "is_day": [${SAMPLE_HOURS.indices.joinToString { if (it < 9) "1" else "0" }}],
    "precipitation_probability": [${SAMPLE_HOURS.indices.joinToString { "${it * 3}" }}]
  },
  "daily": {
    "time": ["2026-11-29", "2026-11-30", "2026-12-01", "2026-12-02", "2026-12-03", "2026-12-04", "2026-12-05"],
    "weather_code": [2, 63, 3, 0, 71, 95, 45],
    "temperature_2m_max": [52.0, 55.1, 48.7, 50.0, 33.2, 61.0, 44.4],
    "temperature_2m_min": [39.5, 41.0, 32.9, 35.5, 25.0, 50.3, 38.8],
    "precipitation_probability_max": [3, 100, 0, null, 80, 61, 10],
    "sunrise": ["2026-11-29T06:58", "2026-11-30T06:59", "2026-12-01T00:00", "2026-12-02T07:01", null,
      "2026-12-04T07:03", "2026-12-05T07:04"],
    "sunset": ["2026-11-29T16:29", "2026-11-30T16:29", "2026-12-01T00:00", "2026-12-02T16:28", "2026-12-03T16:28",
      "2026-12-04T16:28", "2026-12-05T16:28"]
  }
}
"""

class CurrentWeatherTest : StringSpec({
    "maps an Open-Meteo response to the domain" {
        val weather = lenientJson
            .decodeFromString<OpenMeteoForecastDto>(SAMPLE_RESPONSE)
            .toDomain(Location.DEFAULT, UnitSystem.IMPERIAL)

        weather.condition shouldBe WeatherCondition.PARTLY_CLOUDY
        weather.isDay shouldBe true
        weather.temperature shouldBe 48.2
        weather.todayHigh shouldBe 52.0
        weather.todayLow shouldBe 39.5
        weather.windDirectionDegrees shouldBe 300
        weather.observedAt shouldBe LocalDateTime(2026, 11, 29, 10, 15)
    }

    "maps the local forecast, starting with the current hour" {
        val forecast = lenientJson
            .decodeFromString<OpenMeteoForecastDto>(SAMPLE_RESPONSE)
            .toDomain(Location.DEFAULT, UnitSystem.IMPERIAL)
            .forecast

        forecast.hourly.size shouldBe 24
        forecast.hourly.first().time shouldBe LocalDateTime(2026, 11, 29, 10, 0)
        forecast.hourly.first().temperature shouldBe 42.0
        forecast.hourly.last().time shouldBe LocalDateTime(2026, 11, 30, 10, 0)
        forecast.hourly.none { it.time.hour == 13 && it.time.day == 29 } shouldBe true

        forecast.daily.size shouldBe 7
        forecast.daily[1].date shouldBe LocalDate(2026, 11, 30)
        forecast.daily[1].date.dayOfWeek shouldBe DayOfWeek.MONDAY
        forecast.daily[1].condition shouldBe WeatherCondition.RAIN
        forecast.daily[1].precipitationProbability shouldBe 100
        forecast.daily[3].precipitationProbability shouldBe null
    }

    "maps sunrise and sunset, dropping days where the sun doesn't cross the horizon" {
        val daily = lenientJson
            .decodeFromString<OpenMeteoForecastDto>(SAMPLE_RESPONSE)
            .toDomain(Location.DEFAULT, UnitSystem.IMPERIAL)
            .forecast
            .daily

        daily[0].sunrise shouldBe LocalDateTime(2026, 11, 29, 6, 58)
        daily[0].sunset shouldBe LocalDateTime(2026, 11, 29, 16, 29)
        // Polar night: Open-Meteo reports both as midnight.
        daily[2].sunrise shouldBe null
        daily[2].sunset shouldBe null
        // One side missing makes the other meaningless on its own.
        daily[4].sunrise shouldBe null
        daily[4].sunset shouldBe null
    }

    "decodes WMO codes, falling back to UNKNOWN" {
        WeatherCondition.fromWmoCode(0) shouldBe WeatherCondition.CLEAR
        WeatherCondition.fromWmoCode(63) shouldBe WeatherCondition.RAIN
        WeatherCondition.fromWmoCode(99) shouldBe WeatherCondition.THUNDERSTORM_WITH_HAIL
        WeatherCondition.fromWmoCode(42) shouldBe WeatherCondition.UNKNOWN
    }

    "wraps repository failures in a DomainError" {
        val failing = object : CurrentWeatherRepository {
            override suspend fun current(
                location: Location
                , units: UnitSystem
            ): CurrentWeather = error("offline")
        }

        GetCurrentWeatherUseCase(failing)()
            .leftOrNull()
            .shouldBeInstanceOf<DomainError.Unexpected>()
            .message shouldBe "offline"
    }
})
