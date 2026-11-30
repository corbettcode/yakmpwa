package com.corbettcode.yakmpwa.current.domain

import com.corbettcode.yakmpwa.core.weather.Location
import com.corbettcode.yakmpwa.core.weather.UnitSystem
import com.corbettcode.yakmpwa.core.weather.WeatherCondition
import kotlinx.datetime.LocalDateTime

data class CurrentWeather(
    val location: Location
    , val units: UnitSystem
    /** Local wall-clock time at the location. */
    , val observedAt: LocalDateTime
    , val condition: WeatherCondition
    , val isDay: Boolean
    , val temperature: Double
    , val apparentTemperature: Double
    , val todayHigh: Double
    , val todayLow: Double
    , val relativeHumidity: Int
    , val precipitation: Double
    , val cloudCover: Int
    , val surfacePressureHpa: Double
    , val windSpeed: Double
    , val windGusts: Double
    , val windDirectionDegrees: Int
    , val forecast: LocalForecast
)
