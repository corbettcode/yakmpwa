package com.corbettcode.yakmpwa.current.domain

import arrow.core.Either
import com.corbettcode.yakmpwa.core.DomainError
import com.corbettcode.yakmpwa.core.weather.Location

class SearchLocationsUseCase(
    private val repository: LocationSearchRepository
) {
    suspend operator fun invoke(
        query: String
    ): Either<DomainError, List<Location>> = Either
        .catch {
            repository.search(query.trim())
        }
        .mapLeft {
            DomainError.Unexpected(it.message ?: "unknown")
        }

    companion object {
        /** Open-Meteo returns nothing for a single character, so don't spend a request on it. */
        const val MIN_QUERY_LENGTH = 2
    }
}
