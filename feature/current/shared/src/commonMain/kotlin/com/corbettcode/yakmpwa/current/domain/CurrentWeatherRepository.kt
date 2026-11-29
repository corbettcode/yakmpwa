package com.corbettcode.yakmpwa.current.domain

interface CurrentWeatherRepository {
    suspend fun current(
        location: Location
        , units: UnitSystem
    ): CurrentWeather
}
