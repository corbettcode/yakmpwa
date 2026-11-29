package com.corbettcode.yakmpwa.current.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.corbettcode.yakmpwa.current.domain.Location
import com.corbettcode.yakmpwa.current.domain.SearchLocationsUseCase
import kotlinx.coroutines.delay

private const val SEARCH_DEBOUNCE_MILLIS = 350L

private sealed interface SearchState {
    data object Idle : SearchState
    data object Searching : SearchState

    data class Results(
        val locations: List<Location>
    ) : SearchState

    data class Failed(
        val message: String
    ) : SearchState
}

@Composable
internal fun LocationPickerDialog(
    currentLocation: Location
    , searchLocations: SearchLocationsUseCase
    , onSelect: (Location) -> Unit
    , onUseDefault: () -> Unit
    , onDismiss: () -> Unit
) = Dialog(onDismissRequest = onDismiss) {
    var query by remember { mutableStateOf("") }
    var search by remember { mutableStateOf<SearchState>(SearchState.Idle) }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    // Restarting on every keystroke cancels the pending delay, which is what debounces the search.
    LaunchedEffect(query) {
        val trimmed = query.trim()
        if (trimmed.length < SearchLocationsUseCase.MIN_QUERY_LENGTH) {
            search = SearchState.Idle
            return@LaunchedEffect
        }
        delay(SEARCH_DEBOUNCE_MILLIS)
        search = SearchState.Searching
        search = searchLocations(trimmed).fold(
            { SearchState.Failed(it.message) }
            , { SearchState.Results(it) }
        )
    }
    Surface(
        shape = RoundedCornerShape(24.dp)
        , modifier = Modifier
            .widthIn(max = 480.dp)
            .fillMaxWidth()
    ) {
        Column(Modifier.padding(24.dp)) {
            Text(
                text = "Change location"
                , style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Showing ${currentLocation.name}"
                , style = MaterialTheme.typography.bodySmall
                , color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = query
                , onValueChange = { query = it }
                , label = { Text("Search for a city") }
                , singleLine = true
                , modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp, max = 320.dp)
                , contentAlignment = Alignment.Center
            ) {
                when (val s = search) {
                    SearchState.Idle -> SearchHint(
                        "Type at least ${SearchLocationsUseCase.MIN_QUERY_LENGTH} letters of a city name"
                    )
                    SearchState.Searching -> CircularProgressIndicator()
                    is SearchState.Failed -> SearchHint("Search failed: ${s.message}")
                    is SearchState.Results -> if (s.locations.isEmpty()) {
                        SearchHint("No places match \"${query.trim()}\"")
                    } else {
                        SearchResults(s.locations, onSelect)
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth()
                , horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onUseDefault) {
                    Text("Use default")
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    }
}

@Composable
private fun SearchResults(
    locations: List<Location>
    , onSelect: (Location) -> Unit
) = LazyColumn(Modifier.fillMaxWidth()) {
    items(locations) { location ->
        val place = location.name.substringBefore(", ")
        val region = location.name.substringAfter(", ", missingDelimiterValue = "")
        ListItem(
            headlineContent = { Text(place) }
            , supportingContent = region
                .takeIf { it.isNotEmpty() }
                ?.let { { Text(it) } }
            , modifier = Modifier.clickable { onSelect(location) }
        )
    }
}

@Composable
private fun SearchHint(
    text: String
) = Text(
    text = text
    , style = MaterialTheme.typography.bodyMedium
    , color = MaterialTheme.colorScheme.onSurfaceVariant
    , textAlign = TextAlign.Center
)
