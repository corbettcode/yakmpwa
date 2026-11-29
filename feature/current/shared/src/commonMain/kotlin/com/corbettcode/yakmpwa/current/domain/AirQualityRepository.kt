package com.corbettcode.yakmpwa.current.domain

interface AirQualityRepository {
    suspend fun current(
        location: Location
    ): AirQuality
}
