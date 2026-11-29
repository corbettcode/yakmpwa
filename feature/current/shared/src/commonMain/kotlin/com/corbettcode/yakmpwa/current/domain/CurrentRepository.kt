package com.corbettcode.yakmpwa.current.domain

interface CurrentRepository {
    suspend fun all(): List<CurrentItem>
}
