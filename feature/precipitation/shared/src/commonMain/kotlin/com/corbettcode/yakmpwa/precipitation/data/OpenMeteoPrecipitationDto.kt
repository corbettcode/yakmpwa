package com.corbettcode.yakmpwa.precipitation.data

import com.corbettcode.yakmpwa.precipitation.domain.GridSpec
import com.corbettcode.yakmpwa.precipitation.domain.PrecipitationGrid
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

/** One element of the array Open-Meteo returns for a multi-coordinate request, in request order. */
@Serializable
internal data class PointForecastDto(
    val hourly: HourlyPrecipitationDto
)

@Serializable
internal data class HourlyPrecipitationDto(
    val time: List<String>
    , val precipitation: List<Double?>
)

internal fun List<PointForecastDto>.toDomain(
    spec: GridSpec
): PrecipitationGrid {
    check(size == spec.size * spec.size) {
        "Expected ${spec.size * spec.size} grid points, got $size"
    }
    val times = first().hourly.time
    return PrecipitationGrid(
        spec = spec
        , hours = times.map(LocalDateTime::parse)
        // A missing value is treated as dry rather than dropping the frame, so every hour keeps a full grid.
        , frames = times.indices.map { hour ->
            map { point ->
                point.hourly.precipitation.getOrNull(hour) ?: 0.0
            }
        }
    )
}
