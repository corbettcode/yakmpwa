package com.corbettcode.yakmpwa.current.domain

import arrow.core.Either
import com.corbettcode.yakmpwa.core.DomainError

class GetCurrentItemsUseCase(
    private val repository: CurrentRepository
) {
    suspend operator fun invoke(): Either<DomainError, List<CurrentItem>> = Either
        .catch {
            repository.all()
        }
        .mapLeft {
            DomainError.Unexpected(it.message ?: "unknown")
        }
}