package com.corbettcode.yakmpwa.current.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.corbettcode.yakmpwa.core.logging.AppLogger
import com.corbettcode.yakmpwa.current.domain.CurrentWeather
import com.corbettcode.yakmpwa.current.domain.GetAirQualityUseCase
import com.corbettcode.yakmpwa.current.domain.GetCurrentWeatherUseCase
import com.corbettcode.yakmpwa.current.domain.SearchLocationsUseCase
import com.corbettcode.yakmpwa.current.domain.SelectedLocation

sealed interface CurrentUiState {
    data object Loading : CurrentUiState

    data class Loaded(
        val weather: CurrentWeather
        , val isRefreshing: Boolean = false
    ) : CurrentUiState

    data class Error(
        val message: String
    ) : CurrentUiState
}

@Composable
fun CurrentScreen(
    getWeather: GetCurrentWeatherUseCase
    , getAirQuality: GetAirQualityUseCase
    , searchLocations: SearchLocationsUseCase
    , selectedLocation: SelectedLocation
) {
    var location by remember { mutableStateOf(selectedLocation.current()) }
    var isPickingLocation by remember { mutableStateOf(false) }
    var state by remember { mutableStateOf<CurrentUiState>(CurrentUiState.Loading) }
    var refreshRequests by remember { mutableIntStateOf(0) }
    LaunchedEffect(location, refreshRequests) {
        // Keep the last reading on screen while refreshing the same place, instead of flashing back to a
        // spinner; a different place gets the spinner so the old city's numbers are never shown under the new name.
        state = (state as? CurrentUiState.Loaded)
            ?.takeIf { it.weather.location == location }
            ?.copy(isRefreshing = true)
            ?: CurrentUiState.Loading
        state = getWeather(location).fold(
            { CurrentUiState.Error(it.message) }
            , { CurrentUiState.Loaded(it) }
        )
        AppLogger.d { "current weather: $state" }
    }
    // Loaded on its own so a failure here (it is a separate Open-Meteo service) only affects its own section.
    var airQuality by remember { mutableStateOf<AirQualityUiState>(AirQualityUiState.Loading) }
    LaunchedEffect(location, refreshRequests) {
        airQuality = (airQuality as? AirQualityUiState.Loaded)
            ?.takeIf { it.location == location }
            ?: AirQualityUiState.Loading
        airQuality = getAirQuality(location).fold(
            { AirQualityUiState.Unavailable(it.message) }
            , { AirQualityUiState.Loaded(location, it) }
        )
    }
    val weather = (state as? CurrentUiState.Loaded)?.weather
    CompositionLocalProvider(LocalContentColor provides Color.White) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(skyBrush(weather?.condition?.glyph, weather?.isDay ?: true))
            , contentAlignment = Alignment.TopCenter
        ) {
            when (val s = state) {
                CurrentUiState.Loading -> CircularProgressIndicator(
                    color = Color.White
                    , modifier = Modifier.align(Alignment.Center)
                )
                is CurrentUiState.Loaded -> CurrentConditions(
                    weather = s.weather
                    , airQuality = airQuality
                    , isRefreshing = s.isRefreshing
                    , onRefresh = { refreshRequests++ }
                    , onChangeLocation = { isPickingLocation = true }
                )
                is CurrentUiState.Error -> LoadError(
                    message = s.message
                    , onRetry = { refreshRequests++ }
                    , onChangeLocation = { isPickingLocation = true }
                    , modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
    if (isPickingLocation) {
        LocationPickerDialog(
            currentLocation = location
            , searchLocations = searchLocations
            , onSelect = {
                selectedLocation.select(it)
                location = it
                isPickingLocation = false
            }
            , onUseDefault = {
                location = selectedLocation.resetToDefault()
                isPickingLocation = false
            }
            , onDismiss = { isPickingLocation = false }
        )
    }
}

@Composable
private fun CurrentConditions(
    weather: CurrentWeather
    , airQuality: AirQualityUiState
    , isRefreshing: Boolean
    , onRefresh: () -> Unit
    , onChangeLocation: () -> Unit
) = Column(
    modifier = Modifier
        .widthIn(max = 560.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(24.dp)
    , horizontalAlignment = Alignment.CenterHorizontally
) {
    Header(weather, isRefreshing, onRefresh, onChangeLocation)
    Spacer(Modifier.height(24.dp))
    WeatherGlyph(
        condition = weather.condition
        , isDay = weather.isDay
        , modifier = Modifier.size(140.dp)
    )
    Text(
        text = weather.temperature.asDegrees()
        , fontSize = 96.sp
        , fontWeight = FontWeight.Light
    )
    Text(
        text = weather.condition.description
        , style = MaterialTheme.typography.titleLarge
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = "H ${weather.todayHigh.asDegrees()}  ·  L ${weather.todayLow.asDegrees()}"
        , style = MaterialTheme.typography.titleMedium
    )
    Text(
        text = "Feels like ${weather.apparentTemperature.asDegrees()}"
        , style = MaterialTheme.typography.bodyLarge
        , color = LocalContentColor.current.copy(alpha = 0.8f)
    )
    Spacer(Modifier.height(32.dp))
    DetailGrid(weather.details())
    Spacer(Modifier.height(12.dp))
    SunCard(weather)
    Spacer(Modifier.height(32.dp))
    ForecastSection(weather.forecast, weather.units)
    Spacer(Modifier.height(32.dp))
    AirQualitySection(airQuality)
}

@Composable
private fun Header(
    weather: CurrentWeather
    , isRefreshing: Boolean
    , onRefresh: () -> Unit
    , onChangeLocation: () -> Unit
) = Row(
    modifier = Modifier.fillMaxWidth()
    , verticalAlignment = Alignment.CenterVertically
) {
    Column(
        Modifier
            .weight(1f)
            .clickable(onClickLabel = "Change location", onClick = onChangeLocation)
    ) {
        Text(
            text = weather.location.name
            , style = MaterialTheme.typography.headlineSmall
            , fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "Updated ${weather.observedTime()} · ${weather.units.temperatureSymbol}"
            , style = MaterialTheme.typography.bodySmall
            , color = LocalContentColor.current.copy(alpha = 0.8f)
        )
    }
    TextButton(onClick = onChangeLocation) {
        Text(
            text = "Change"
            , color = Color.White
        )
    }
    TextButton(
        onClick = onRefresh
        , enabled = !isRefreshing
    ) {
        Text(
            text = if (isRefreshing) "Refreshing…" else "Refresh"
            , color = Color.White
        )
    }
}

@Composable
internal fun DetailGrid(
    details: List<WeatherDetail>
) = Column(
    modifier = Modifier.fillMaxWidth()
    , verticalArrangement = Arrangement.spacedBy(12.dp)
) {
    details
        .chunked(2)
        .forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth()
                , horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { detail ->
                    DetailTile(detail, Modifier.weight(1f))
                }
            }
        }
}

@Composable
private fun DetailTile(
    detail: WeatherDetail
    , modifier: Modifier = Modifier
) = Column(
    modifier = modifier
        .clip(RoundedCornerShape(16.dp))
        .background(Color.White.copy(alpha = 0.15f))
        .padding(16.dp)
) {
    Text(
        text = detail.label.uppercase()
        , style = MaterialTheme.typography.labelMedium
        , color = LocalContentColor.current.copy(alpha = 0.75f)
    )
    Spacer(Modifier.height(4.dp))
    Text(
        text = detail.value
        , style = MaterialTheme.typography.titleLarge
    )
}

@Composable
private fun LoadError(
    message: String
    , onRetry: () -> Unit
    , onChangeLocation: () -> Unit
    , modifier: Modifier = Modifier
) = Column(
    modifier = modifier.padding(24.dp)
    , horizontalAlignment = Alignment.CenterHorizontally
) {
    Text(
        text = "Couldn't load current conditions"
        , style = MaterialTheme.typography.titleMedium
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = message
        , style = MaterialTheme.typography.bodySmall
        , textAlign = TextAlign.Center
        , color = LocalContentColor.current.copy(alpha = 0.8f)
    )
    Spacer(Modifier.height(16.dp))
    OutlinedButton(onClick = onRetry) {
        Text("Try again", color = Color.White)
    }
    TextButton(onClick = onChangeLocation) {
        Text("Change location", color = Color.White)
    }
}
