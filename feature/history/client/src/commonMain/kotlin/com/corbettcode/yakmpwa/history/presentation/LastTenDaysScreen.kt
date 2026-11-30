package com.corbettcode.yakmpwa.history.presentation

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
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
import com.corbettcode.yakmpwa.core.location.SelectedLocation
import com.corbettcode.yakmpwa.core.ui.DetailGrid
import com.corbettcode.yakmpwa.core.ui.Footer
import com.corbettcode.yakmpwa.core.ui.WeatherDetail
import com.corbettcode.yakmpwa.core.ui.asDegrees
import com.corbettcode.yakmpwa.core.ui.shortName
import com.corbettcode.yakmpwa.core.ui.weather.TemperatureRangeBar
import com.corbettcode.yakmpwa.core.ui.weather.WeatherGlyph
import com.corbettcode.yakmpwa.core.ui.weather.skyBrush
import com.corbettcode.yakmpwa.core.ui.withDecimals
import com.corbettcode.yakmpwa.core.weather.UnitSystem
import com.corbettcode.yakmpwa.history.data.OpenMeteoRecentWeatherRepository
import com.corbettcode.yakmpwa.history.domain.GetRecentWeatherUseCase
import com.corbettcode.yakmpwa.history.domain.PastDay
import com.corbettcode.yakmpwa.history.domain.RecentWeather
import kotlin.math.roundToInt

private val RAIN_TEXT_COLOR = Color(0xFFB3E5FC)

sealed interface LastTenDaysUiState {
    data object Loading : LastTenDaysUiState

    data class Loaded(
        val weather: RecentWeather
    ) : LastTenDaysUiState

    data class Error(
        val message: String
    ) : LastTenDaysUiState
}

@Composable
fun LastTenDaysScreen(
    getRecentWeather: GetRecentWeatherUseCase
    , selectedLocation: SelectedLocation
) {
    // Read on entry: the location is picked on the main tab, and switching tabs recreates this screen.
    val location = remember { selectedLocation.current() }
    var state by remember { mutableStateOf<LastTenDaysUiState>(LastTenDaysUiState.Loading) }
    var refreshRequests by remember { mutableIntStateOf(0) }
    LaunchedEffect(location, refreshRequests) {
        state = LastTenDaysUiState.Loading
        state = getRecentWeather(location).fold(
            { LastTenDaysUiState.Error(it.message) }
            , { LastTenDaysUiState.Loaded(it) }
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
                LastTenDaysUiState.Loading -> CircularProgressIndicator(
                    color = Color.White
                    , modifier = Modifier.align(Alignment.Center)
                )
                is LastTenDaysUiState.Loaded -> RecentDays(
                    weather = s.weather
                    , onRefresh = { refreshRequests++ }
                )
                is LastTenDaysUiState.Error -> Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                    , horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Couldn't load the last ${OpenMeteoRecentWeatherRepository.PAST_DAYS} days"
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
private fun RecentDays(
    weather: RecentWeather
    , onRefresh: () -> Unit
) = Column(
    modifier = Modifier
        .widthIn(max = 560.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(24.dp)
    , horizontalAlignment = Alignment.CenterHorizontally
) {
    Row(
        modifier = Modifier.fillMaxWidth()
        , verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = weather.location.name
                , style = MaterialTheme.typography.headlineSmall
                , fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Last ${weather.days.size} days · ${weather.units.temperatureSymbol}"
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
    Spacer(Modifier.height(24.dp))
    if (weather.days.isEmpty()) {
        Text(
            text = "No recent observations for this location."
            , style = MaterialTheme.typography.bodyLarge
        )
    } else {
        DetailGrid(weather.summary())
        Spacer(Modifier.height(12.dp))
        DayList(weather.days, weather.units)
    }
    Spacer(Modifier.height(32.dp))
    Footer()
}

private fun RecentWeather.summary(): List<WeatherDetail> {
    val totalPrecipitation = days.sumOf { it.precipitation ?: 0.0 }
    val warmest = days.maxBy { it.high }
    val coldest = days.minBy { it.low }
    return listOf(
        WeatherDetail("Total precipitation", totalPrecipitation.precipitationLabel(units))
        , WeatherDetail("Wet days", "${days.count { it.isWet(units) }} of ${days.size}")
        , WeatherDetail("Warmest", "${warmest.high.asDegrees()} ${warmest.date.dayOfWeek.shortName()}")
        , WeatherDetail("Coldest", "${coldest.low.asDegrees()} ${coldest.date.dayOfWeek.shortName()}")
    )
}

/** Below a trace amount the gauge is measuring dew or noise, not a wet day. */
private fun PastDay.isWet(
    units: UnitSystem
): Boolean = (precipitation ?: 0.0) >= when (units) {
    UnitSystem.IMPERIAL -> 0.01
    UnitSystem.METRIC -> 0.2
}

private fun Double.precipitationLabel(
    units: UnitSystem
): String = "${withDecimals(if (units == UnitSystem.IMPERIAL) 2 else 1)} ${units.precipitationSymbol}"

@Composable
private fun DayList(
    days: List<PastDay>
    , units: UnitSystem
) {
    // One scale for the whole period, so the bars compare across days.
    val periodLow = days.minOf { it.low }
    val periodHigh = days.maxOf { it.high }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.15f))
            .padding(16.dp)
        , verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "DAY BY DAY"
            , style = MaterialTheme.typography.labelMedium
            , color = LocalContentColor.current.copy(alpha = 0.75f)
        )
        Spacer(Modifier.height(4.dp))
        days
            .asReversed()
            .forEachIndexed { index, day ->
                PastDayRow(
                    day = day
                    , label = if (index == 0) "Yesterday" else "${day.date.dayOfWeek.shortName()} ${day.date.day}"
                    , units = units
                    , periodLow = periodLow
                    , periodHigh = periodHigh
                )
            }
    }
}

@Composable
private fun PastDayRow(
    day: PastDay
    , label: String
    , units: UnitSystem
    , periodLow: Double
    , periodHigh: Double
) = Row(
    modifier = Modifier.fillMaxWidth()
    , verticalAlignment = Alignment.CenterVertically
) {
    Text(
        text = label
        , style = MaterialTheme.typography.titleMedium
        , modifier = Modifier.width(88.dp)
    )
    WeatherGlyph(
        condition = day.condition
        , isDay = true
        , modifier = Modifier.size(32.dp)
    )
    Column(
        modifier = Modifier.width(64.dp)
        , horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = day
                .precipitation
                ?.takeIf { day.isWet(units) }
                ?.precipitationLabel(units)
                .orEmpty()
            , style = MaterialTheme.typography.labelSmall
            , color = RAIN_TEXT_COLOR
        )
        day.maxWindSpeed?.let {
            Text(
                text = "${it.roundToInt()} ${units.windSpeedSymbol}"
                , style = MaterialTheme.typography.labelSmall
                , color = LocalContentColor.current.copy(alpha = 0.7f)
            )
        }
    }
    Text(
        text = day.low.asDegrees()
        , style = MaterialTheme.typography.titleMedium
        , color = LocalContentColor.current.copy(alpha = 0.75f)
        , textAlign = TextAlign.End
        , modifier = Modifier.width(40.dp)
    )
    TemperatureRangeBar(
        low = day.low
        , high = day.high
        , scaleLow = periodLow
        , scaleHigh = periodHigh
        , modifier = Modifier
            .weight(1f)
            .height(6.dp)
            .padding(horizontal = 10.dp)
    )
    Text(
        text = day.high.asDegrees()
        , style = MaterialTheme.typography.titleMedium
        , modifier = Modifier.width(40.dp)
    )
}
