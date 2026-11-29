package com.corbettcode.yakmpwa.current

import androidx.compose.runtime.Composable
import com.corbettcode.yakmpwa.core.ui.Feature
import com.corbettcode.yakmpwa.current.data.InMemoryCurrentRepository
import com.corbettcode.yakmpwa.current.domain.GetCurrentItemsUseCase
import com.corbettcode.yakmpwa.current.presentation.CurrentScreen

object CurrentFeature : Feature {
    override val title = "Current"
    private val getItems = GetCurrentItemsUseCase(InMemoryCurrentRepository())
    @Composable override fun Content() = CurrentScreen(getItems)
}