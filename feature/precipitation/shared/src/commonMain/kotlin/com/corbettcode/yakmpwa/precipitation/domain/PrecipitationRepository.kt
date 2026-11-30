package com.corbettcode.yakmpwa.precipitation.domain

interface PrecipitationRepository {
    suspend fun grid(
        spec: GridSpec
    ): PrecipitationGrid
}
