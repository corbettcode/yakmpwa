package com.corbettcode.yakmpwa.history.domain

import arrow.core.Either
import com.corbettcode.yakmpwa.core.DomainError
import com.corbettcode.yakmpwa.core.weather.Location
import com.corbettcode.yakmpwa.core.weather.UnitSystem

class GetRecentWeatherUseCase(
    private val repository: RecentWeatherRepository
) {
    suspend operator fun invoke(
        location: Location = Location.DEFAULT
        , units: UnitSystem = UnitSystem.DEFAULT
    ): Either<DomainError, RecentWeather> = Either
        .catch {
            repository.recent(location, units)
        }
        .mapLeft {
            DomainError.Unexpected(it.message ?: "unknown")
        }
}
