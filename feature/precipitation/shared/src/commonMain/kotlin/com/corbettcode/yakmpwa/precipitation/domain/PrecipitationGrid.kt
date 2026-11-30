package com.corbettcode.yakmpwa.precipitation.domain

import com.corbettcode.yakmpwa.core.weather.Location
import kotlin.math.PI
import kotlin.math.cos
import kotlinx.datetime.LocalDateTime

private const val KM_PER_DEGREE_LATITUDE = 111.2

/** Above this the hour counts as wet; smaller amounts are model drizzle noise. */
const val WET_HOUR_MM = 0.1

/** A square of [size] x [size] forecast points centred on [center], [spanKm] from edge to edge. */
data class GridSpec(
    val center: Location
    , val size: Int = 9
    , val spanKm: Double = 300.0
) {
    /** Row-major, north row first and west column first, so index = row * size + column. */
    fun points(): List<Pair<Double, Double>> {
        val latitudeStep = spanKm / KM_PER_DEGREE_LATITUDE / (size - 1)
        // A degree of longitude shrinks towards the poles; widen the step so the grid stays square on the ground.
        val longitudeStep = latitudeStep / cos(center.latitude * PI / 180).coerceAtLeast(0.1)
        val half = (size - 1) / 2.0
        return (0 until size).flatMap { row ->
            (0 until size).map { column ->
                val latitude = (center.latitude + (half - row) * latitudeStep).coerceIn(-89.9, 89.9)
                val longitude = center.longitude + (column - half) * longitudeStep
                latitude to normalizedLongitude(longitude)
            }
        }
    }
}

private fun normalizedLongitude(
    longitude: Double
): Double = ((longitude + 540) % 360) - 180

/** Hourly precipitation (mm per hour) over a [GridSpec], one frame per hour starting with the current one. */
data class PrecipitationGrid(
    val spec: GridSpec
    , val hours: List<LocalDateTime>
    /** frames[hour][row * size + column], in millimetres. */
    , val frames: List<List<Double>>
) {
    private val centerIndex = (spec.size / 2) * spec.size + spec.size / 2

    /** First forecast hour with measurable precipitation at the centre point, or null if it stays dry. */
    fun firstWetHourAtCenter(): Int? = frames
        .indexOfFirst { it[centerIndex] >= WET_HOUR_MM }
        .takeIf { it >= 0 }

    /** How many consecutive hours, starting at [from], stay wet at the centre point. */
    fun wetHoursAtCenterFrom(
        from: Int
    ): Int = frames
        .drop(from)
        .takeWhile { it[centerIndex] >= WET_HOUR_MM }
        .size

    fun isDryEverywhere(): Boolean = frames.all { frame ->
        frame.all { it < WET_HOUR_MM }
    }
}
