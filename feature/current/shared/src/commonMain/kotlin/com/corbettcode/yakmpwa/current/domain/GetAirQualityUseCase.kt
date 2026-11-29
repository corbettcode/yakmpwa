package com.corbettcode.yakmpwa.current.domain

import arrow.core.Either
import com.corbettcode.yakmpwa.core.DomainError

class GetAirQualityUseCase(
    private val repository: AirQualityRepository
) {
    suspend operator fun invoke(
        location: Location
    ): Either<DomainError, AirQuality> = Either
        .catch {
            repository.current(location)
        }
        .mapLeft {
            DomainError.Unexpected(it.message ?: "unknown")
        }
}
