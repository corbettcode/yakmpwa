package com.corbettcode.yakmpwa.current.data

import com.corbettcode.yakmpwa.current.domain.CurrentItem
import com.corbettcode.yakmpwa.current.domain.CurrentItemId
import com.corbettcode.yakmpwa.current.domain.CurrentRepository

class InMemoryCurrentRepository : CurrentRepository {
    private val items = listOf(
        CurrentItem(CurrentItemId.generate(), "First current item")
        , CurrentItem(CurrentItemId.generate(), "Second current item")
    )

    override suspend fun all() = items
}