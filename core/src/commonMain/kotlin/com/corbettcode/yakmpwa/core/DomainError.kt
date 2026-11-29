package com.corbettcode.yakmpwa.core

sealed interface DomainError {
    val message: String

    data class Unexpected(
        override val message: String
    ) : DomainError
}