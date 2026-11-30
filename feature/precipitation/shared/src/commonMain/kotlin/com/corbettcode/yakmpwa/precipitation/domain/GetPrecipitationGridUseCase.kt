package com.corbettcode.yakmpwa.precipitation.domain

import arrow.core.Either
import com.corbettcode.yakmpwa.core.DomainError
import com.corbettcode.yakmpwa.core.weather.Location

class GetPrecipitationGridUseCase(
    private val repository: PrecipitationRepository
) {
    suspend operator fun invoke(
        center: Location = Location.DEFAULT
    ): Either<DomainError, PrecipitationGrid> = Either
        .catch {
            repository.grid(GridSpec(center))
        }
        .mapLeft {
            DomainError.Unexpected(it.message ?: "unknown")
        }
}
