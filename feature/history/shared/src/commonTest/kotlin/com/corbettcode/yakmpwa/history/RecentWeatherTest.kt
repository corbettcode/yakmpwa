package com.corbettcode.yakmpwa.history

import com.corbettcode.yakmpwa.core.DomainError
import com.corbettcode.yakmpwa.core.network.lenientJson
import com.corbettcode.yakmpwa.core.weather.Location
import com.corbettcode.yakmpwa.core.weather.UnitSystem
import com.corbettcode.yakmpwa.core.weather.WeatherCondition
import com.corbettcode.yakmpwa.history.data.OpenMeteoRecentDto
import com.corbettcode.yakmpwa.history.data.toDomain
import com.corbettcode.yakmpwa.history.domain.GetRecentWeatherUseCase
import com.corbettcode.yakmpwa.history.domain.RecentWeather
import com.corbettcode.yakmpwa.history.domain.RecentWeatherRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.datetime.LocalDate

/** Shaped like a past_days=10&forecast_days=0 response; the 23rd has no high, as Open-Meteo sometimes sends. */
private const val SAMPLE_RESPONSE = """
{
  "timezone": "America/New_York",
  "daily": {
    "time": ["2026-11-20", "2026-11-21", "2026-11-22", "2026-11-23", "2026-11-24", "2026-11-25", "2026-11-26",
      "2026-11-27", "2026-11-28", "2026-11-29"],
    "weather_code": [3, 3, 45, 3, 0, 3, 63, 51, 3, 3],
    "temperature_2m_max": [70.7, 66.6, 60.1, null, 50.4, 43.0, 52.5, 57.2, 51.1, 55.8],
    "temperature_2m_min": [45.3, 46.8, 54.1, 50.2, 35.2, 32.0, 42.4, 43.3, 41.9, 39.9],
    "precipitation_sum": [0.0, 0.0, 0.0, 0.0, 0.0, null, 1.61, 0.02, 0.0, 0.0],
    "wind_speed_10m_max": [5.9, 6.5, 8.0, 12.8, 14.6, 11.2, 26.1, 16.7, 19.3, 9.6]
  }
}
"""

class RecentWeatherTest : StringSpec({
    "maps past days oldest first, skipping days without temperatures" {
        val weather = lenientJson
            .decodeFromString<OpenMeteoRecentDto>(SAMPLE_RESPONSE)
            .toDomain(Location.DEFAULT, UnitSystem.IMPERIAL)

        weather.days.size shouldBe 9
        weather.days.first().date shouldBe LocalDate(2026, 11, 20)
        weather.days.last().date shouldBe LocalDate(2026, 11, 29)
        weather.days.none { it.date == LocalDate(2026, 11, 23) } shouldBe true
        val rainy = weather.days.single { it.date == LocalDate(2026, 11, 26) }
        rainy.condition shouldBe WeatherCondition.RAIN
        rainy.precipitation shouldBe 1.61
        rainy.maxWindSpeed shouldBe 26.1
        weather.days.single { it.date == LocalDate(2026, 11, 25) }.precipitation shouldBe null
    }

    "wraps repository failures in a DomainError" {
        val failing = object : RecentWeatherRepository {
            override suspend fun recent(
                location: Location
                , units: UnitSystem
            ): RecentWeather = error("offline")
        }

        GetRecentWeatherUseCase(failing)()
            .leftOrNull()
            .shouldBeInstanceOf<DomainError.Unexpected>()
            .message shouldBe "offline"
    }
})
