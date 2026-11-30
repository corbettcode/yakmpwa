package com.corbettcode.yakmpwa.history.domain

import com.corbettcode.yakmpwa.core.weather.Location
import com.corbettcode.yakmpwa.core.weather.UnitSystem
import com.corbettcode.yakmpwa.core.weather.WeatherCondition
import kotlinx.datetime.LocalDate

/** Observed weather for the days before today at the location, oldest first. */
data class RecentWeather(
    val location: Location
    , val units: UnitSystem
    , val days: List<PastDay>
)

data class PastDay(
    val date: LocalDate
    , val condition: WeatherCondition
    , val high: Double
    , val low: Double
    , val precipitation: Double?
    , val maxWindSpeed: Double?
)
