package com.corbettcode.yakmpwa.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.koin.compose.KoinApplication
import org.koin.dsl.koinConfiguration

/**
 *  One configuration for the app's lifetime; Koin is started once, not on every recomposition.
 */
private val koinConfiguration = koinConfiguration {
    modules(koinModules)
}

/**
 * Starts Koin (for koinViewModel() and koinInject() in the slices) around the app shell.
 */
@Composable
fun App() = KoinApplication(
    configuration = koinConfiguration
) {
    AppShell()
}

/**
 * Renders the main application shell.
 *
 * Applies the app Material theme and surface, displays a primary tab row for the
 * configured feature list, tracks the currently selected tab in Compose state,
 * and renders the selected feature's composable content below the tabs.
 */
@Composable
private fun AppShell() = MaterialTheme {
    Surface {
        var selected by remember { mutableStateOf(0) }
        Column {
            PrimaryTabRow(selectedTabIndex = selected) {
                features.forEachIndexed { i, f ->
                    Tab(
                        selected = selected == i
                        , onClick = { selected = i }
                        , text = { Text(f.title) }
                    )
                }
            }
            features[selected].Content()
        }
    }
}