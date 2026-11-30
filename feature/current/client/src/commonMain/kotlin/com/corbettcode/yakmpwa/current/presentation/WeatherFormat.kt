package com.corbettcode.yakmpwa.current.presentation

import com.corbettcode.yakmpwa.current.domain.CurrentWeather
import com.corbettcode.yakmpwa.current.domain.UnitSystem
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlinx.datetime.LocalTime

private val COMPASS_POINTS = listOf(
    "N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE"
    , "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW"
)

private const val INHG_PER_HPA = 0.02953

internal data class WeatherDetail(
    val label: String
    , val value: String
)

internal fun Double.asDegrees(): String = "${roundToInt()}°"

internal fun compassPoint(
    degrees: Int
): String = COMPASS_POINTS[((degrees.mod(360)) / 22.5).roundToInt() % COMPASS_POINTS.size]

/** Kotlin/JS prints 1.0 as "1", so decimals are formatted by hand to look the same on every target. */
internal fun Double.withDecimals(
    places: Int
): String {
    var scale = 1
    repeat(places) { scale *= 10 }
    val scaled = (this * scale).roundToInt()
    val sign = if (scaled < 0) "-" else ""
    val whole = abs(scaled) / scale
    val fraction = (abs(scaled) % scale)
        .toString()
        .padStart(places, '0')
    return if (places == 0) "$sign$whole" else "$sign$whole.$fraction"
}

internal fun CurrentWeather.observedTime(): String = observedAt.time.clockLabel(units)

/** 12-hour clock for imperial users, 24-hour otherwise, matching each region's usual convention. */
internal fun LocalTime.clockLabel(
    units: UnitSystem
): String {
    val minutes = minute.toString().padStart(2, '0')
    return when (units) {
        UnitSystem.IMPERIAL -> {
            val twelveHour = (hour % 12).takeIf { it != 0 } ?: 12
            "$twelveHour:$minutes ${if (hour < 12) "AM" else "PM"}"
        }
        UnitSystem.METRIC -> "${hour.toString().padStart(2, '0')}:$minutes"
    }
}

internal fun Duration.hoursAndMinutes(): String {
    val hours = inWholeHours
    val minutes = inWholeMinutes % 60
    return if (hours == 0L) "${minutes}m" else "${hours}h ${minutes}m"
}

internal fun CurrentWeather.details(): List<WeatherDetail> = listOf(
    WeatherDetail("Humidity", "$relativeHumidity%")
    , WeatherDetail(
        "Wind"
        , "${windSpeed.roundToInt()} ${units.windSpeedSymbol} ${compassPoint(windDirectionDegrees)}"
    )
    , WeatherDetail("Gusts", "${windGusts.roundToInt()} ${units.windSpeedSymbol}")
    , WeatherDetail(
        "Precipitation"
        , "${precipitation.withDecimals(if (units == UnitSystem.IMPERIAL) 2 else 1)} ${units.precipitationSymbol}"
    )
    , WeatherDetail("Cloud cover", "$cloudCover%")
    , WeatherDetail(
        "Pressure"
        , when (units) {
            UnitSystem.IMPERIAL -> "${(surfacePressureHpa * INHG_PER_HPA).withDecimals(2)} inHg"
            UnitSystem.METRIC -> "${surfacePressureHpa.roundToInt()} hPa"
        }
    )
)
