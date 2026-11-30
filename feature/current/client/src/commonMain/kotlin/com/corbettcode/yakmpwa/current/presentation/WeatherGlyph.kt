package com.corbettcode.yakmpwa.current.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.corbettcode.yakmpwa.current.domain.WeatherCondition
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The few visual families the many WMO conditions collapse into. */
internal enum class Glyph {
    SUN,
    PARTLY_CLOUDY,
    CLOUD,
    FOG,
    RAIN,
    SNOW,
    STORM
}

internal val WeatherCondition.glyph: Glyph
    get() = when (this) {
        WeatherCondition.CLEAR, WeatherCondition.MAINLY_CLEAR -> Glyph.SUN
        WeatherCondition.PARTLY_CLOUDY -> Glyph.PARTLY_CLOUDY
        WeatherCondition.OVERCAST, WeatherCondition.UNKNOWN -> Glyph.CLOUD
        WeatherCondition.FOG -> Glyph.FOG
        WeatherCondition.DRIZZLE
            , WeatherCondition.FREEZING_DRIZZLE
            , WeatherCondition.RAIN
            , WeatherCondition.FREEZING_RAIN
            , WeatherCondition.RAIN_SHOWERS -> Glyph.RAIN
        WeatherCondition.SNOW, WeatherCondition.SNOW_SHOWERS -> Glyph.SNOW
        WeatherCondition.THUNDERSTORM, WeatherCondition.THUNDERSTORM_WITH_HAIL -> Glyph.STORM
    }

/** Background sky for the screen, chosen so white text stays readable on every variant. */
internal fun skyBrush(
    glyph: Glyph?
    , isDay: Boolean
): Brush = Brush.verticalGradient(
    when {
        glyph == Glyph.STORM -> listOf(Color(0xFF232526), Color(0xFF414345))
        !isDay -> listOf(Color(0xFF0F2027), Color(0xFF2C5364))
        glyph == Glyph.PARTLY_CLOUDY -> listOf(Color(0xFF3F6FA8), Color(0xFF7FA9D6))
        glyph == Glyph.CLOUD || glyph == Glyph.FOG -> listOf(Color(0xFF55636F), Color(0xFF8E9BA7))
        glyph == Glyph.RAIN -> listOf(Color(0xFF37474F), Color(0xFF607D8B))
        glyph == Glyph.SNOW -> listOf(Color(0xFF4F6D8C), Color(0xFF93AECA))
        else -> listOf(Color(0xFF1F6FD1), Color(0xFF56B4E9))
    }
)

internal val SUN_COLOR = Color(0xFFFFD54F)
private val MOON_COLOR = Color(0xFFFFF3C4)
private val CLOUD_COLOR = Color(0xFFF5F7FA)
private val DARK_CLOUD_COLOR = Color(0xFFB0BEC5)
private val RAIN_COLOR = Color(0xFF90CAF9)

@Composable
fun WeatherGlyph(
    condition: WeatherCondition
    , isDay: Boolean
    , modifier: Modifier = Modifier
) = Canvas(
    modifier.semantics {
        contentDescription = condition.description
    }
) {
    val w = size.minDimension
    val cloudCenter = Offset(center.x, size.height * 0.42f)
    when (condition.glyph) {
        Glyph.SUN -> drawSky(center, w * 0.24f, isDay)
        Glyph.PARTLY_CLOUDY -> {
            drawSky(Offset(center.x + w * 0.14f, size.height * 0.34f), w * 0.17f, isDay)
            drawCloud(Offset(center.x - w * 0.06f, size.height * 0.56f), w * 0.66f, CLOUD_COLOR)
        }
        Glyph.CLOUD -> drawCloud(Offset(center.x, size.height * 0.5f), w * 0.84f, CLOUD_COLOR)
        Glyph.FOG -> drawFog(w)
        Glyph.RAIN -> {
            drawCloud(cloudCenter, w * 0.78f, DARK_CLOUD_COLOR)
            drawRain(cloudCenter, w)
        }
        Glyph.SNOW -> {
            drawCloud(cloudCenter, w * 0.78f, CLOUD_COLOR)
            drawSnow(cloudCenter, w)
        }
        Glyph.STORM -> {
            drawCloud(cloudCenter, w * 0.78f, DARK_CLOUD_COLOR)
            drawBolt(cloudCenter, w)
        }
    }
}

private fun DrawScope.drawSky(
    center: Offset
    , radius: Float
    , isDay: Boolean
) = if (isDay) drawSun(center, radius) else drawMoon(center, radius)

private fun DrawScope.drawSun(
    center: Offset
    , radius: Float
) {
    repeat(8) { i ->
        val angle = i * PI / 4
        val direction = Offset(cos(angle).toFloat(), sin(angle).toFloat())
        drawLine(
            color = SUN_COLOR
            , start = center + direction * (radius * 1.35f)
            , end = center + direction * (radius * 1.75f)
            , strokeWidth = radius * 0.18f
            , cap = StrokeCap.Round
        )
    }
    drawCircle(SUN_COLOR, radius, center)
}

private fun DrawScope.drawMoon(
    center: Offset
    , radius: Float
) {
    val disc = Path().apply {
        addOval(Rect(center, radius))
    }
    val bite = Path().apply {
        addOval(Rect(center + Offset(radius * 0.45f, -radius * 0.3f), radius * 0.85f))
    }
    drawPath(
        Path().apply {
            op(disc, bite, PathOperation.Difference)
        }
        , MOON_COLOR
    )
}

/** [center] is the middle of the cloud's flat base; the puffs rise above it. */
private fun DrawScope.drawCloud(
    center: Offset
    , width: Float
    , color: Color
) {
    val baseHeight = width * 0.26f
    drawRoundRect(
        color = color
        , topLeft = Offset(center.x - width / 2, center.y - baseHeight / 2)
        , size = Size(width, baseHeight)
        , cornerRadius = CornerRadius(baseHeight / 2)
    )
    drawCircle(color, width * 0.18f, center + Offset(-width * 0.2f, -width * 0.08f))
    drawCircle(color, width * 0.25f, center + Offset(width * 0.06f, -width * 0.14f))
    drawCircle(color, width * 0.15f, center + Offset(width * 0.3f, -width * 0.04f))
}

private fun DrawScope.drawRain(
    cloudCenter: Offset
    , w: Float
) = listOf(-0.2f, 0f, 0.2f).forEach { dx ->
    val top = cloudCenter + Offset(w * dx, w * 0.2f)
    drawLine(
        color = RAIN_COLOR
        , start = top
        , end = top + Offset(-w * 0.06f, w * 0.18f)
        , strokeWidth = w * 0.045f
        , cap = StrokeCap.Round
    )
}

private fun DrawScope.drawSnow(
    cloudCenter: Offset
    , w: Float
) = listOf(
    Offset(-0.22f, 0.22f), Offset(0f, 0.24f), Offset(0.22f, 0.22f)
    , Offset(-0.11f, 0.36f), Offset(0.11f, 0.36f)
).forEach { flake ->
    drawCircle(CLOUD_COLOR, w * 0.04f, cloudCenter + flake * w)
}

private fun DrawScope.drawBolt(
    cloudCenter: Offset
    , w: Float
) {
    val origin = cloudCenter + Offset(0f, w * 0.1f)
    val bolt = Path().apply {
        listOf(
            Offset(0.04f, 0f), Offset(-0.09f, 0.2f), Offset(0f, 0.2f)
            , Offset(-0.05f, 0.4f), Offset(0.11f, 0.14f), Offset(0.02f, 0.14f), Offset(0.1f, 0f)
        )
            .map { origin + it * w }
            .forEachIndexed { i, point ->
                if (i == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
            }
        close()
    }
    drawPath(bolt, SUN_COLOR)
}

private fun DrawScope.drawFog(
    w: Float
) = listOf(0.3f to 0.7f, 0.45f to 0.8f, 0.6f to 0.6f, 0.75f to 0.75f).forEach { (y, length) ->
    drawLine(
        color = CLOUD_COLOR.copy(alpha = 0.85f)
        , start = Offset(center.x - w * length / 2, size.height * y)
        , end = Offset(center.x + w * length / 2, size.height * y)
        , strokeWidth = w * 0.07f
        , cap = StrokeCap.Round
    )
}
