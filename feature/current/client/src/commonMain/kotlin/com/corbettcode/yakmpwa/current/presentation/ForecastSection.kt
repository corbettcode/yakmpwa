package com.corbettcode.yakmpwa.current.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.corbettcode.yakmpwa.current.domain.DailyForecast
import com.corbettcode.yakmpwa.current.domain.HourlyForecast
import com.corbettcode.yakmpwa.current.domain.LocalForecast
import com.corbettcode.yakmpwa.current.domain.UnitSystem
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDateTime

/** Below this the chance of rain is noise and only clutters the row. */
private const val MIN_SHOWN_PRECIPITATION_PROBABILITY = 20

private val RAIN_TEXT_COLOR = Color(0xFFB3E5FC)
private val COOL_COLOR = Color(0xFF81D4FA)
private val WARM_COLOR = Color(0xFFFFB74D)

@Composable
internal fun ForecastSection(
    forecast: LocalForecast
    , units: UnitSystem
    , modifier: Modifier = Modifier
) = Column(
    modifier = modifier.fillMaxWidth()
    , verticalArrangement = Arrangement.spacedBy(12.dp)
) {
    Text(
        text = "Local forecast"
        , style = MaterialTheme.typography.titleLarge
    )
    if (forecast.hourly.isNotEmpty()) {
        ForecastCard(title = "Next 24 hours") {
            HourlyStrip(forecast.hourly, units)
        }
    }
    if (forecast.daily.isNotEmpty()) {
        ForecastCard(title = "${forecast.daily.size}-day forecast") {
            DailyList(forecast.daily)
        }
    }
}

@Composable
private fun ForecastCard(
    title: String
    , content: @Composable () -> Unit
) = Column(
    modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(Color.White.copy(alpha = 0.15f))
        .padding(vertical = 16.dp)
) {
    Text(
        text = title.uppercase()
        , style = MaterialTheme.typography.labelMedium
        , color = LocalContentColor.current.copy(alpha = 0.75f)
        , modifier = Modifier.padding(horizontal = 16.dp)
    )
    Spacer(Modifier.height(12.dp))
    content()
}

@Composable
private fun HourlyStrip(
    hours: List<HourlyForecast>
    , units: UnitSystem
) = LazyRow(
    horizontalArrangement = Arrangement.spacedBy(4.dp)
    , contentPadding = PaddingValues(horizontal = 12.dp)
) {
    itemsIndexed(hours) { index, hour ->
        Column(
            modifier = Modifier.width(56.dp)
            , horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (index == 0) "Now" else hour.time.hourLabel(units)
                , style = MaterialTheme.typography.labelMedium
            )
            Spacer(Modifier.height(6.dp))
            WeatherGlyph(
                condition = hour.condition
                , isDay = hour.isDay
                , modifier = Modifier.size(32.dp)
            )
            PrecipitationChance(hour.precipitationProbability)
            Text(
                text = hour.temperature.asDegrees()
                , style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun DailyList(
    days: List<DailyForecast>
) {
    // Bars share one scale across the week so the days can be compared at a glance.
    val weekLow = days.minOf { it.low }
    val weekHigh = days.maxOf { it.high }
    Column(
        modifier = Modifier.padding(horizontal = 16.dp)
        , verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        days.forEachIndexed { index, day ->
            Row(
                modifier = Modifier.fillMaxWidth()
                , verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (index == 0) "Today" else day.date.dayOfWeek.shortName()
                    , style = MaterialTheme.typography.titleMedium
                    , modifier = Modifier.width(64.dp)
                )
                WeatherGlyph(
                    condition = day.condition
                    , isDay = true
                    , modifier = Modifier.size(32.dp)
                )
                Column(
                    modifier = Modifier.width(44.dp)
                    , horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PrecipitationChance(day.precipitationProbability)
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
                    , scaleLow = weekLow
                    , scaleHigh = weekHigh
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
        }
    }
}

@Composable
private fun PrecipitationChance(
    probability: Int?
) = Text(
    text = probability
        ?.takeIf { it >= MIN_SHOWN_PRECIPITATION_PROBABILITY }
        ?.let { "$it%" }
        .orEmpty()
    , style = MaterialTheme.typography.labelSmall
    , color = RAIN_TEXT_COLOR
)

@Composable
private fun TemperatureRangeBar(
    low: Double
    , high: Double
    , scaleLow: Double
    , scaleHigh: Double
    , modifier: Modifier = Modifier
) = Canvas(modifier) {
    val span = (scaleHigh - scaleLow).takeIf { it > 0 } ?: 1.0
    val y = size.height / 2
    val stroke = size.height
    val start = ((low - scaleLow) / span).toFloat() * size.width
    val end = ((high - scaleLow) / span).toFloat() * size.width
    drawLine(
        color = Color.White.copy(alpha = 0.2f)
        , start = Offset(0f, y)
        , end = Offset(size.width, y)
        , strokeWidth = stroke
        , cap = StrokeCap.Round
    )
    drawLine(
        brush = Brush.horizontalGradient(
            listOf(COOL_COLOR, WARM_COLOR)
            , startX = 0f
            , endX = size.width
        )
        , start = Offset(start, y)
        , end = Offset(end, y)
        , strokeWidth = stroke
        , cap = StrokeCap.Round
    )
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

private fun DayOfWeek.shortName(): String = name
    .take(3)
    .lowercase()
    .replaceFirstChar { it.uppercase() }
