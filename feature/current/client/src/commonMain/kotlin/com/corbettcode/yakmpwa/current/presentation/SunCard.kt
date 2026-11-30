package com.corbettcode.yakmpwa.current.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.corbettcode.yakmpwa.core.ui.weather.SUN_COLOR
import com.corbettcode.yakmpwa.current.domain.CurrentWeather
import kotlin.math.PI
import kotlin.math.sin
import kotlin.time.Duration
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant

private const val ARC_SEGMENTS = 64

/**
 * Wall-clock difference at the location. Treating both as UTC ignores a DST switch between them: daylight length
 * is never affected (clocks change overnight), but the overnight countdown to sunrise is an hour off twice a year.
 */
private operator fun LocalDateTime.minus(
    other: LocalDateTime
): Duration = toInstant(TimeZone.UTC) - other.toInstant(TimeZone.UTC)

@Composable
internal fun SunCard(
    weather: CurrentWeather
    , modifier: Modifier = Modifier
) {
    val today = weather.forecast.daily.firstOrNull() ?: return
    val sunrise = today.sunrise
    val sunset = today.sunset
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.15f))
            .padding(16.dp)
    ) {
        Text(
            text = "SUNRISE & SUNSET"
            , style = MaterialTheme.typography.labelMedium
            , color = LocalContentColor.current.copy(alpha = 0.75f)
        )
        Spacer(Modifier.height(12.dp))
        if (sunrise == null || sunset == null) {
            Text(
                text = "The sun doesn't rise or set here today."
                , style = MaterialTheme.typography.bodyLarge
            )
            return@Column
        }
        val now = weather.observedAt
        SunArc(
            progress = ((now - sunrise) / (sunset - sunrise)).toFloat()
            , modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .semantics {
                    contentDescription = "Sun position between sunrise and sunset"
                }
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth()
            , horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SunFigure("Sunrise", sunrise.time.clockLabel(weather.units), Alignment.Start)
            SunFigure("Daylight", (sunset - sunrise).hoursAndMinutes(), Alignment.CenterHorizontally)
            SunFigure("Sunset", sunset.time.clockLabel(weather.units), Alignment.End)
        }
        nextSunEvent(weather, now, sunrise, sunset)?.let {
            Spacer(Modifier.height(12.dp))
            Text(
                text = it
                , style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/** After today's sunset the next event is tomorrow's sunrise, if the forecast has one. */
private fun nextSunEvent(
    weather: CurrentWeather
    , now: LocalDateTime
    , sunrise: LocalDateTime
    , sunset: LocalDateTime
): String? = when {
    now < sunrise -> "Sunrise in ${(sunrise - now).hoursAndMinutes()}"
    now < sunset -> "Sunset in ${(sunset - now).hoursAndMinutes()}"
    else -> weather.forecast.daily
        .getOrNull(1)
        ?.sunrise
        ?.let { tomorrow ->
            "Sunrise in ${(tomorrow - now).hoursAndMinutes()}, at ${tomorrow.time.clockLabel(weather.units)}"
        }
}

@Composable
private fun SunFigure(
    label: String
    , value: String
    , alignment: Alignment.Horizontal
) = Column(horizontalAlignment = alignment) {
    Text(
        text = label
        , style = MaterialTheme.typography.labelMedium
        , color = LocalContentColor.current.copy(alpha = 0.75f)
    )
    Text(
        text = value
        , style = MaterialTheme.typography.titleLarge
    )
}

/** The sun's path from sunrise (left) to sunset (right); [progress] outside 0..1 means it is below the horizon. */
@Composable
private fun SunArc(
    progress: Float
    , modifier: Modifier = Modifier
) = Canvas(modifier) {
    val inset = 8.dp.toPx()
    val horizonY = size.height - 4.dp.toPx()
    val left = inset
    val right = size.width - inset
    val arcHeight = horizonY - inset
    fun pointAt(
        fraction: Float
    ) = Offset(
        left + (right - left) * fraction
        , horizonY - sin(PI * fraction).toFloat() * arcHeight
    )
    fun arcUpTo(
        fraction: Float
    ) = Path().apply {
        moveTo(left, horizonY)
        val steps = (ARC_SEGMENTS * fraction).toInt().coerceAtLeast(1)
        for (i in 1..steps) {
            val point = pointAt(fraction * i / steps)
            lineTo(point.x, point.y)
        }
    }
    val stroke = 2.dp.toPx()
    drawLine(
        color = Color.White.copy(alpha = 0.35f)
        , start = Offset(0f, horizonY)
        , end = Offset(size.width, horizonY)
        , strokeWidth = 1.dp.toPx()
    )
    drawPath(
        path = arcUpTo(1f)
        , color = Color.White.copy(alpha = 0.4f)
        , style = Stroke(
            width = stroke
            , pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 6.dp.toPx()))
        )
    )
    if (progress in 0f..1f) {
        drawPath(
            path = arcUpTo(progress)
            , color = SUN_COLOR
            , style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        val sun = pointAt(progress)
        drawCircle(SUN_COLOR.copy(alpha = 0.3f), 11.dp.toPx(), sun)
        drawCircle(SUN_COLOR, 7.dp.toPx(), sun)
    }
    drawCircle(Color.White, 3.dp.toPx(), Offset(left, horizonY))
    drawCircle(Color.White, 3.dp.toPx(), Offset(right, horizonY))
}
