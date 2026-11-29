package com.corbettcode.yakmpwa.current.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.corbettcode.yakmpwa.core.logging.AppLogger
import com.corbettcode.yakmpwa.current.domain.GetCurrentItemsUseCase
import com.corbettcode.yakmpwa.current.domain.CurrentItem

sealed interface CurrentUiState {
    data object Loading : CurrentUiState
    data class Loaded(
        val items: List<CurrentItem>
    ) : CurrentUiState

    data class Error(
        val message: String
    ) : CurrentUiState
}

@Composable
fun CurrentScreen(
    getItems: GetCurrentItemsUseCase
) {
    var state by remember { mutableStateOf<CurrentUiState>(CurrentUiState.Loading) }
    LaunchedEffect(Unit) {
        state = getItems().fold(
            { CurrentUiState.Error(it.toString()) }
            , { CurrentUiState.Loaded(it) }
        )
        AppLogger.d { "current slice loaded" }
    }
    when (val s = state) {
        CurrentUiState.Loading -> Text("Loading…")
        is CurrentUiState.Loaded -> Column { s.items.forEach { Text(it.title) } }
        is CurrentUiState.Error -> Text(s.message)
    }
}