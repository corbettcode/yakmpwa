package com.corbettcode.yakmpwa.history.domain

import com.corbettcode.yakmpwa.core.weather.Location
import com.corbettcode.yakmpwa.core.weather.UnitSystem

interface RecentWeatherRepository {
    suspend fun recent(
        location: Location
        , units: UnitSystem
    ): RecentWeather
}
