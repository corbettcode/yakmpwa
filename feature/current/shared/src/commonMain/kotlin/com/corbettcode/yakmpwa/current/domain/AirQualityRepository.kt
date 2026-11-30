package com.corbettcode.yakmpwa.current.domain

import com.corbettcode.yakmpwa.core.weather.Location

interface AirQualityRepository {
    suspend fun current(
        location: Location
    ): AirQuality
}
