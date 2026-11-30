package com.corbettcode.yakmpwa.core.ui

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.datetime.DayOfWeek

fun Double.asDegrees(): String = "${roundToInt()}°"

/** Kotlin/JS prints 1.0 as "1", so decimals are formatted by hand to look the same on every target. */
fun Double.withDecimals(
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

fun DayOfWeek.shortName(): String = name
    .take(3)
    .lowercase()
    .replaceFirstChar { it.uppercase() }
