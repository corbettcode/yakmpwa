package com.corbettcode.yakmpwa.current.domain

import com.corbettcode.yakmpwa.core.weather.Location

interface LocationSearchRepository {
    suspend fun search(
        query: String
    ): List<Location>
}
