package com.corbettcode.yakmpwa.precipitation.presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.corbettcode.yakmpwa.core.location.SelectedLocation
import com.corbettcode.yakmpwa.core.ui.Footer
import com.corbettcode.yakmpwa.core.ui.weather.skyBrush
import com.corbettcode.yakmpwa.core.weather.Location
import com.corbettcode.yakmpwa.core.weather.UnitSystem
import com.corbettcode.yakmpwa.precipitation.domain.GetPrecipitationGridUseCase
import com.corbettcode.yakmpwa.precipitation.domain.GridSpec
import com.corbettcode.yakmpwa.precipitation.domain.PrecipitationGrid
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDateTime

private const val FRAME_MILLIS = 700L

/** Most of a frame is spent blending into the next hour, so a playing loop flows rather than ticks. */
private const val BLEND_MILLIS = 550

private const val KM_PER_MILE = 1.609

sealed interface PrecipitationMapUiState {
    data object Loading : PrecipitationMapUiState

    data class Loaded(
        val grid: PrecipitationGrid
    ) : PrecipitationMapUiState

    data class Error(
        val message: String
    ) : PrecipitationMapUiState
}

@Composable
fun PrecipitationMapScreen(
    getGrid: GetPrecipitationGridUseCase
    , selectedLocation: SelectedLocation
) {
    // Read on entry: the location is picked on the Current tab, and switching tabs recreates this screen.
    val location = remember { selectedLocation.current() }
    var state by remember { mutableStateOf<PrecipitationMapUiState>(PrecipitationMapUiState.Loading) }
    var refreshRequests by remember { mutableIntStateOf(0) }
    LaunchedEffect(location, refreshRequests) {
        state = PrecipitationMapUiState.Loading
        state = getGrid(location).fold(
            { PrecipitationMapUiState.Error(it.message) }
            , { PrecipitationMapUiState.Loaded(it) }
        )
    }
    CompositionLocalProvider(LocalContentColor provides Color.White) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(skyBrush(null, true))
            , contentAlignment = Alignment.TopCenter
        ) {
            when (val s = state) {
                PrecipitationMapUiState.Loading -> CircularProgressIndicator(
                    color = Color.White
                    , modifier = Modifier.align(Alignment.Center)
                )
                is PrecipitationMapUiState.Loaded -> MapContent(
                    location = location
                    , grid = s.grid
                    , units = UnitSystem.DEFAULT
                    , onRefresh = { refreshRequests++ }
                )
                is PrecipitationMapUiState.Error -> Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                    , horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Couldn't load the precipitation map"
                        , style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = s.message
                        , style = MaterialTheme.typography.bodySmall
                        , textAlign = TextAlign.Center
                        , color = LocalContentColor.current.copy(alpha = 0.8f)
                    )
                    Spacer(Modifier.height(16.dp))
                    OutlinedButton(onClick = { refreshRequests++ }) {
                        Text("Try again", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun MapContent(
    location: Location
    , grid: PrecipitationGrid
    , units: UnitSystem
    , onRefresh: () -> Unit
) = Column(
    modifier = Modifier
        .widthIn(max = 560.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(24.dp)
    , horizontalAlignment = Alignment.CenterHorizontally
) {
    var hour by remember(grid) { mutableIntStateOf(0) }
    var isPlaying by remember(grid) { mutableStateOf(false) }
    LaunchedEffect(isPlaying, grid) {
        while (isPlaying) {
            delay(FRAME_MILLIS)
            hour = (hour + 1) % grid.hours.size
        }
    }
    val position = remember(grid) { Animatable(0f) }
    LaunchedEffect(hour) {
        // Blend into a neighbouring hour; snap on bigger jumps, like the loop wrapping back to now.
        if (abs(hour - position.value) > 1.5f) {
            position.snapTo(hour.toFloat())
        } else {
            position.animateTo(hour.toFloat(), tween(BLEND_MILLIS, easing = LinearEasing))
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth()
        , verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = location.name
                , style = MaterialTheme.typography.headlineSmall
                , fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Forecast precipitation · next ${grid.hours.size} hours"
                , style = MaterialTheme.typography.bodySmall
                , color = LocalContentColor.current.copy(alpha = 0.8f)
            )
        }
        TextButton(onClick = onRefresh) {
            Text(
                text = "Refresh"
                , color = Color.White
            )
        }
    }
    Spacer(Modifier.height(16.dp))
    Text(
        text = grid.outlook(units)
        , style = MaterialTheme.typography.titleMedium
        , textAlign = TextAlign.Center
        , modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(16.dp))
    PrecipitationMap(
        spec = grid.spec
        , values = grid.frameAt(position.value)
        , modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .semantics {
                contentDescription = "Forecast precipitation map around ${location.name}"
            }
    )
    Spacer(Modifier.height(12.dp))
    Row(
        modifier = Modifier.fillMaxWidth()
        , verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = { isPlaying = !isPlaying }) {
            Text(
                text = if (isPlaying) "Pause" else "Play"
                , color = Color.White
            )
        }
        Text(
            text = if (hour == 0) "Now" else "${grid.hours[hour].hourLabel(units)}  (+$hour h)"
            , style = MaterialTheme.typography.titleMedium
            , modifier = Modifier.weight(1f)
            , textAlign = TextAlign.End
        )
    }
    Slider(
        value = hour.toFloat()
        , onValueChange = {
            isPlaying = false
            hour = it.roundToInt()
        }
        , valueRange = 0f..(grid.hours.size - 1).toFloat()
        , steps = (grid.hours.size - 2).coerceAtLeast(0)
        , colors = SliderDefaults.colors(
            thumbColor = Color.White
            , activeTrackColor = Color.White
            , inactiveTrackColor = Color.White.copy(alpha = 0.3f)
            , activeTickColor = Color.Transparent
            , inactiveTickColor = Color.Transparent
        )
    )
    Spacer(Modifier.height(8.dp))
    Legend()
    Spacer(Modifier.height(12.dp))
    Text(
        text = "${grid.spec.distanceLabel(units)} across, rings every ${ringLabel(units)}. " +
            "Model forecast from Open-Meteo, not observed radar."
        , style = MaterialTheme.typography.bodySmall
        , color = LocalContentColor.current.copy(alpha = 0.7f)
        , textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(32.dp))
    Footer()
}

@Composable
private fun Legend() = Column(Modifier.fillMaxWidth()) {
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
    ) {
        drawRect(Brush.horizontalGradient(PRECIPITATION_STOPS.map { it.second }))
    }
    Spacer(Modifier.height(4.dp))
    Row(
        modifier = Modifier.fillMaxWidth()
        , horizontalArrangement = Arrangement.SpaceBetween
    ) {
        listOf("Light", "Moderate", "Heavy", "Extreme").forEach {
            Text(
                text = it
                , style = MaterialTheme.typography.labelSmall
                , color = LocalContentColor.current.copy(alpha = 0.8f)
            )
        }
    }
}

/** The forecast at a fractional hour, linearly blended between the two hours around it. */
private fun PrecipitationGrid.frameAt(
    position: Float
): List<Double> {
    val lower = position.toInt().coerceIn(0, frames.lastIndex)
    val upper = (lower + 1).coerceAtMost(frames.lastIndex)
    val fraction = position - lower
    if (fraction <= 0f || lower == upper) return frames[lower]
    return frames[lower].zip(frames[upper]) { from, to ->
        from + (to - from) * fraction
    }
}

/** One line answering "will it rain here, and when", from the grid's centre point. */
private fun PrecipitationGrid.outlook(
    units: UnitSystem
): String {
    val start = firstWetHourAtCenter()
    return when {
        isDryEverywhere() -> "No precipitation expected nearby in the next ${hours.size} hours"
        start == null -> "Precipitation around, but none expected here in the next ${hours.size} hours"
        start == 0 -> {
            val wetHours = wetHoursAtCenterFrom(0)
            if (wetHours >= hours.size) {
                "Precipitation here for at least the next ${hours.size} hours"
            } else {
                "Precipitation here now, easing around ${hours[wetHours].hourLabel(units)}"
            }
        }
        else -> "Precipitation likely here from around ${hours[start].hourLabel(units)}"
    }
}

private fun GridSpec.distanceLabel(
    units: UnitSystem
): String = when (units) {
    UnitSystem.IMPERIAL -> "About ${(spanKm / KM_PER_MILE).roundToInt()} mi"
    UnitSystem.METRIC -> "About ${spanKm.roundToInt()} km"
}

private fun ringLabel(
    units: UnitSystem
): String = when (units) {
    UnitSystem.IMPERIAL -> "${(RING_SPACING_KM / KM_PER_MILE).roundToInt()} mi"
    UnitSystem.METRIC -> "${RING_SPACING_KM.roundToInt()} km"
}

/** 12-hour clock for imperial users, 24-hour otherwise, matching each region's usual convention. */
private fun LocalDateTime.hourLabel(
    units: UnitSystem
): String = when (units) {
    UnitSystem.IMPERIAL -> {
        val twelveHour = (hour % 12).takeIf { it != 0 } ?: 12
        "$twelveHour ${if (hour < 12) "AM" else "PM"}"
    }
    UnitSystem.METRIC -> "${hour.toString().padStart(2, '0')}:00"
}
