package com.corbettcode.yakmpwa.current

import com.corbettcode.yakmpwa.core.DomainError
import com.corbettcode.yakmpwa.current.data.OpenMeteoCurrentWeatherRepository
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

private const val SAMPLE_RESPONSE = """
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
  "daily": {
    "time": ["2026-11-29"],
    "temperature_2m_max": [52.0],
    "temperature_2m_min": [39.5]
  }
}
"""

class CurrentWeatherTest : StringSpec({
    "maps an Open-Meteo response to the domain" {
        val weather = OpenMeteoCurrentWeatherRepository.json
            .decodeFromString<OpenMeteoForecastDto>(SAMPLE_RESPONSE)
            .toDomain(Location.DEFAULT, UnitSystem.IMPERIAL)

        weather.condition shouldBe WeatherCondition.PARTLY_CLOUDY
        weather.isDay shouldBe true
        weather.temperature shouldBe 48.2
        weather.todayHigh shouldBe 52.0
        weather.todayLow shouldBe 39.5
        weather.windDirectionDegrees shouldBe 300
        weather.observedAt shouldBe "2026-11-29T10:15"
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
