package com.corbettcode.yakmpwa.current.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/** Upcoming weather at the location, in the location's local time. */
data class LocalForecast(
    val hourly: List<HourlyForecast>
    , val daily: List<DailyForecast>
)

data class HourlyForecast(
    val time: LocalDateTime
    , val condition: WeatherCondition
    , val isDay: Boolean
    , val temperature: Double
    , val precipitationProbability: Int?
)

data class DailyForecast(
    val date: LocalDate
    , val condition: WeatherCondition
    , val high: Double
    , val low: Double
    , val precipitationProbability: Int?
)
