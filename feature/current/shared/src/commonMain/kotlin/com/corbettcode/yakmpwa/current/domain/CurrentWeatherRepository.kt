package com.corbettcode.yakmpwa.current.domain

import com.corbettcode.yakmpwa.core.weather.Location
import com.corbettcode.yakmpwa.core.weather.UnitSystem

interface CurrentWeatherRepository {
    suspend fun current(
        location: Location
        , units: UnitSystem
    ): CurrentWeather
}
