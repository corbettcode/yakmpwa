package com.corbettcode.yakmpwa.current.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.corbettcode.yakmpwa.core.ui.DetailGrid
import com.corbettcode.yakmpwa.core.ui.WeatherDetail
import com.corbettcode.yakmpwa.core.ui.withDecimals
import com.corbettcode.yakmpwa.core.weather.Location
import com.corbettcode.yakmpwa.current.domain.AirQuality
import com.corbettcode.yakmpwa.current.domain.AqiCategory
import kotlin.math.roundToInt

/** The scale has no upper limit; past this the marker just sits at the end of the bar. */
private const val AQI_SCALE_MAX = 500

private const val CONCENTRATION_UNIT = "µg/m³"

sealed interface AirQualityUiState {
    data object Loading : AirQualityUiState

    data class Loaded(
        val location: Location
        , val airQuality: AirQuality
    ) : AirQualityUiState

    data class Unavailable(
        val message: String
    ) : AirQualityUiState
}

/** The US EPA's published colour for each band, so the bar reads like every other AQI display. */
private val AqiCategory.color: Color
    get() = when (this) {
        AqiCategory.GOOD -> Color(0xFF00E400)
        AqiCategory.MODERATE -> Color(0xFFFFFF00)
        AqiCategory.UNHEALTHY_FOR_SENSITIVE_GROUPS -> Color(0xFFFF7E00)
        AqiCategory.UNHEALTHY -> Color(0xFFFF0000)
        AqiCategory.VERY_UNHEALTHY -> Color(0xFF8F3F97)
        AqiCategory.HAZARDOUS -> Color(0xFF7E0023)
    }

@Composable
internal fun AirQualitySection(
    state: AirQualityUiState
    , modifier: Modifier = Modifier
) = Column(
    modifier = modifier.fillMaxWidth()
    , verticalArrangement = Arrangement.spacedBy(12.dp)
) {
    Text(
        text = "Air quality"
        , style = MaterialTheme.typography.titleLarge
    )
    when (state) {
        AirQualityUiState.Loading -> AirQualityCard {
            CircularProgressIndicator(
                color = Color.White
                , modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }
        is AirQualityUiState.Unavailable -> AirQualityCard {
            Text(
                text = "Air quality isn't available right now."
                , style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = state.message
                , style = MaterialTheme.typography.bodySmall
                , color = LocalContentColor.current.copy(alpha = 0.75f)
            )
        }
        is AirQualityUiState.Loaded -> {
            AqiCard(state.airQuality)
            DetailGrid(state.airQuality.pollutantDetails())
        }
    }
}

@Composable
private fun AirQualityCard(
    content: @Composable ColumnScope.() -> Unit
) = Column(
    modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(Color.White.copy(alpha = 0.15f))
        .padding(16.dp)
    , content = content
)

@Composable
private fun AqiCard(
    airQuality: AirQuality
) = AirQualityCard {
    val category = airQuality.category
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = airQuality.usAqi.toString()
            , style = MaterialTheme.typography.displaySmall
            , fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.width(16.dp))
        Column {
            Text(
                text = category.label
                , style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "US AQI"
                , style = MaterialTheme.typography.labelMedium
                , color = LocalContentColor.current.copy(alpha = 0.75f)
            )
        }
    }
    Spacer(Modifier.height(12.dp))
    AqiScale(
        aqi = airQuality.usAqi
        , modifier = Modifier
            .fillMaxWidth()
            .height(14.dp)
            .semantics {
                contentDescription = "Air quality index ${airQuality.usAqi}, ${category.label}"
            }
    )
    Spacer(Modifier.height(12.dp))
    Text(
        text = category.advice
        , style = MaterialTheme.typography.bodyMedium
    )
}

/**
 * One equal-width segment per EPA band rather than a linear 0–500 bar: on a linear bar "Good" would be a
 * sliver, yet it is where most readings fall.
 */
@Composable
private fun AqiScale(
    aqi: Int
    , modifier: Modifier = Modifier
) = Box(modifier) {
    Canvas(Modifier.matchParentSize()) {
        val bands = AqiCategory.entries
        val gap = 2.dp.toPx()
        val barHeight = size.height * 0.5f
        val barTop = (size.height - barHeight) / 2
        val segmentWidth = (size.width - gap * (bands.size - 1)) / bands.size
        bands.forEachIndexed { i, band ->
            drawRoundRect(
                color = band.color
                , topLeft = Offset(i * (segmentWidth + gap), barTop)
                , size = Size(segmentWidth, barHeight)
                , cornerRadius = CornerRadius(barHeight / 2)
            )
        }
        val category = AqiCategory.fromUsAqi(aqi)
        val bandEnd = minOf(category.range.last, AQI_SCALE_MAX)
        val withinBand = ((aqi - category.range.first).toFloat() / (bandEnd - category.range.first + 1))
            .coerceIn(0f, 1f)
        val markerX = (category.ordinal * (segmentWidth + gap) + withinBand * segmentWidth)
            .coerceIn(size.height / 2, size.width - size.height / 2)
        val marker = Offset(markerX, size.height / 2)
        drawCircle(Color.Black.copy(alpha = 0.4f), size.height / 2, marker)
        drawCircle(Color.White, size.height / 2 - 2.dp.toPx(), marker)
    }
}

private fun Double?.concentration(): String = when {
    this == null -> "—"
    this < 100 -> "${withDecimals(1)} $CONCENTRATION_UNIT"
    else -> "${roundToInt()} $CONCENTRATION_UNIT"
}

internal fun AirQuality.pollutantDetails(): List<WeatherDetail> = listOf(
    WeatherDetail("PM2.5", pm25.concentration())
    , WeatherDetail("PM10", pm10.concentration())
    , WeatherDetail("Ozone", ozone.concentration())
    , WeatherDetail("Nitrogen dioxide", nitrogenDioxide.concentration())
    , WeatherDetail("Sulfur dioxide", sulphurDioxide.concentration())
    , WeatherDetail("Carbon monoxide", carbonMonoxide.concentration())
)
