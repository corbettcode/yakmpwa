package com.corbettcode.yakmpwa.current.domain

interface LocationSearchRepository {
    suspend fun search(
        query: String
    ): List<Location>
}
