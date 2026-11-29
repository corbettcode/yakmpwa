package com.corbettcode.yakmpwa.current.domain

/** Sky/precipitation state, decoded from a WMO 4677 weather interpretation code. */
enum class WeatherCondition(
    val description: String
    , private val wmoCodes: Set<Int>
) {
    CLEAR("Clear", setOf(0)),
    MAINLY_CLEAR("Mainly clear", setOf(1)),
    PARTLY_CLOUDY("Partly cloudy", setOf(2)),
    OVERCAST("Overcast", setOf(3)),
    FOG("Fog", setOf(45, 48)),
    DRIZZLE("Drizzle", setOf(51, 53, 55)),
    FREEZING_DRIZZLE("Freezing drizzle", setOf(56, 57)),
    RAIN("Rain", setOf(61, 63, 65)),
    FREEZING_RAIN("Freezing rain", setOf(66, 67)),
    SNOW("Snow", setOf(71, 73, 75, 77)),
    RAIN_SHOWERS("Rain showers", setOf(80, 81, 82)),
    SNOW_SHOWERS("Snow showers", setOf(85, 86)),
    THUNDERSTORM("Thunderstorm", setOf(95)),
    THUNDERSTORM_WITH_HAIL("Thunderstorm with hail", setOf(96, 99)),
    UNKNOWN("Unknown", emptySet());

    companion object {
        fun fromWmoCode(
            code: Int
        ): WeatherCondition = entries
            .firstOrNull {
                code in it.wmoCodes
            }
            ?: UNKNOWN
    }
}
