package com.corbettcode.yakmpwa.precipitation.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.corbettcode.yakmpwa.precipitation.domain.GridSpec
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.min
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.Canvas as BitmapCanvas

/**
 * Pixels of the shading image per grid cell. The image stays small and the GPU's bilinear filtering scales it up
 * to the screen, so the cost doesn't grow with the map's size.
 */
private const val PIXELS_PER_CELL = 8

internal const val RING_SPACING_KM = 50.0

/** Below this nothing is drawn, so dry areas stay clear instead of tinted. */
private const val VISIBLE_MM = 0.05

/** mm/h stops of the classic radar palette: light rain is cool, downpours run warm. */
internal val PRECIPITATION_STOPS = listOf(
    0.1 to Color(0xFF81D4FA)
    , 0.5 to Color(0xFF4CAF50)
    , 2.0 to Color(0xFFFFEB3B)
    , 5.0 to Color(0xFFFF9800)
    , 10.0 to Color(0xFFF44336)
    , 25.0 to Color(0xFFD500F9)
)

/** Interpolated on a log scale, since rain rates span orders of magnitude. */
internal fun precipitationColor(
    millimetres: Double
): Color {
    if (millimetres < VISIBLE_MM) return Color.Transparent
    val (firstMm, firstColor) = PRECIPITATION_STOPS.first()
    if (millimetres <= firstMm) {
        val fade = ((millimetres - VISIBLE_MM) / (firstMm - VISIBLE_MM)).toFloat()
        return firstColor.copy(alpha = 0.3f + 0.5f * fade)
    }
    val upper = PRECIPITATION_STOPS.indexOfFirst { it.first >= millimetres }
    if (upper == -1) return PRECIPITATION_STOPS.last().second.copy(alpha = 0.85f)
    val (lowMm, lowColor) = PRECIPITATION_STOPS[upper - 1]
    val (highMm, highColor) = PRECIPITATION_STOPS[upper]
    val fraction = ((ln(millimetres) - ln(lowMm)) / (ln(highMm) - ln(lowMm))).toFloat()
    return lerp(lowColor, highColor, fraction).copy(alpha = 0.85f)
}

/**
 * The grid seen from above, north up: precipitation shading, range rings around the selected location and a
 * marker at its centre. [values] are in grid order, row-major from the north-west corner.
 */
@Composable
internal fun PrecipitationMap(
    spec: GridSpec
    , values: List<Double>
    , modifier: Modifier = Modifier
) {
    val shading = remember(spec.size, values) { shadingImage(spec.size, values) }
    Canvas(modifier) {
        val side = min(size.width, size.height)
        val origin = Offset((size.width - side) / 2, (size.height - side) / 2)
        drawRect(
            color = Color(0xFF14202B)
            , topLeft = origin
            , size = Size(side, side)
        )
        drawImage(
            image = shading
            , dstOffset = IntOffset(origin.x.roundToInt(), origin.y.roundToInt())
            , dstSize = IntSize(side.roundToInt(), side.roundToInt())
            , filterQuality = FilterQuality.High
        )
        val center = origin + Offset(side / 2, side / 2)
        val pixelsPerKm = side / spec.spanKm.toFloat()
        var ringKm = RING_SPACING_KM
        while (ringKm <= spec.spanKm / 2) {
            drawCircle(
                color = Color.White.copy(alpha = 0.25f)
                , radius = (ringKm * pixelsPerKm).toFloat()
                , center = center
                , style = Stroke(width = 1.dp.toPx())
            )
            ringKm += RING_SPACING_KM
        }
        drawCircle(Color.White, 6.dp.toPx(), center)
        drawCircle(Color(0xFF1F6FD1), 4.dp.toPx(), center)
    }
}

/** One pixel per sample, bicubic between grid points so bands curve instead of following the grid lines. */
private fun shadingImage(
    gridSize: Int
    , values: List<Double>
): ImageBitmap {
    val pixels = (gridSize - 1) * PIXELS_PER_CELL + 1
    val image = ImageBitmap(pixels, pixels)
    val canvas = BitmapCanvas(image)
    val paint = Paint().apply { isAntiAlias = false }
    val grid = values.toDoubleArray()
    for (y in 0 until pixels) {
        for (x in 0 until pixels) {
            val millimetres = grid.bicubic(
                gridSize = gridSize
                , row = y.toDouble() / PIXELS_PER_CELL
                , column = x.toDouble() / PIXELS_PER_CELL
            )
            val color = precipitationColor(millimetres)
            if (color.alpha == 0f) continue
            paint.color = color
            canvas.drawRect(x.toFloat(), y.toFloat(), x + 1f, y + 1f, paint)
        }
    }
    return image
}

/** Catmull-Rom spline through four evenly spaced values, evaluated between [p1] and [p2]. */
private fun catmullRom(
    p0: Double
    , p1: Double
    , p2: Double
    , p3: Double
    , t: Double
): Double = 0.5 * (
    2 * p1 +
        (p2 - p0) * t +
        (2 * p0 - 5 * p1 + 4 * p2 - p3) * t * t +
        (3 * p1 - p0 - 3 * p2 + p3) * t * t * t
    )

/** Edges repeat the outermost values; the spline can overshoot below zero next to a sharp edge, so it is clamped. */
private fun DoubleArray.bicubic(
    gridSize: Int
    , row: Double
    , column: Double
): Double {
    val top = floor(row).toInt().coerceAtMost(gridSize - 2)
    val left = floor(column).toInt().coerceAtMost(gridSize - 2)
    val down = row - top
    val across = column - left
    fun at(
        r: Int
        , c: Int
    ) = this[r.coerceIn(0, gridSize - 1) * gridSize + c.coerceIn(0, gridSize - 1)]
    fun rowAt(
        r: Int
    ) = catmullRom(at(r, left - 1), at(r, left), at(r, left + 1), at(r, left + 2), across)
    return catmullRom(rowAt(top - 1), rowAt(top), rowAt(top + 1), rowAt(top + 2), down).coerceAtLeast(0.0)
}
