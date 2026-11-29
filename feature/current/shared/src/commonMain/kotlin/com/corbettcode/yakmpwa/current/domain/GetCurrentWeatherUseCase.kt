package com.corbettcode.yakmpwa.current.domain

import arrow.core.Either
import com.corbettcode.yakmpwa.core.DomainError

class GetCurrentWeatherUseCase(
    private val repository: CurrentWeatherRepository
) {
    suspend operator fun invoke(
        location: Location = Location.DEFAULT
        , units: UnitSystem = UnitSystem.DEFAULT
    ): Either<DomainError, CurrentWeather> = Either
        .catch {
            repository.current(location, units)
        }
        .mapLeft {
            DomainError.Unexpected(it.message ?: "unknown")
        }
}
