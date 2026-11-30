package com.corbettcode.yakmpwa.core.ui.weather

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap

private val COOL_COLOR = Color(0xFF81D4FA)
private val WARM_COLOR = Color(0xFFFFB74D)

@Composable
fun TemperatureRangeBar(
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
