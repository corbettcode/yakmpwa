package com.corbettcode.yakmpwa.current.domain

import arrow.core.Either
import com.corbettcode.yakmpwa.core.DomainError
import com.corbettcode.yakmpwa.core.weather.Location
import com.corbettcode.yakmpwa.core.weather.UnitSystem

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
