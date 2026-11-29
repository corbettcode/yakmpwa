package com.corbettcode.yakmpwa.current

import com.corbettcode.yakmpwa.current.data.InMemoryCurrentRepository
import com.corbettcode.yakmpwa.current.domain.GetCurrentItemsUseCase
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldNotBeEmpty

class GetCurrentItemsUseCaseTest : StringSpec({
    "returns items" {
        GetCurrentItemsUseCase(InMemoryCurrentRepository())()
            .getOrNull()!!
            .shouldNotBeEmpty()
    }
})