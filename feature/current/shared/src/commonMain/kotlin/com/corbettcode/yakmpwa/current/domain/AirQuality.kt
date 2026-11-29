package com.corbettcode.yakmpwa.current.domain

/** Current air quality at a location. Concentrations are in µg/m³; null where the model has no data. */
data class AirQuality(
    val observedAt: String
    , val usAqi: Int
    , val pm25: Double?
    , val pm10: Double?
    , val ozone: Double?
    , val nitrogenDioxide: Double?
    , val sulphurDioxide: Double?
    , val carbonMonoxide: Double?
) {
    val category: AqiCategory
        get() = AqiCategory.fromUsAqi(usAqi)
}

/** The US EPA Air Quality Index bands, with the EPA's own wording for what each band means for health. */
enum class AqiCategory(
    val range: IntRange
    , val label: String
    , val advice: String
) {
    GOOD(
        0..50
        , "Good"
        , "Air quality is satisfactory, and air pollution poses little or no risk."
    ),
    MODERATE(
        51..100
        , "Moderate"
        , "Air quality is acceptable. Unusually sensitive people should consider reducing prolonged outdoor exertion."
    ),
    UNHEALTHY_FOR_SENSITIVE_GROUPS(
        101..150
        , "Unhealthy for sensitive groups"
        , "People with heart or lung disease, older adults and children should reduce prolonged outdoor exertion."
    ),
    UNHEALTHY(
        151..200
        , "Unhealthy"
        , "Everyone may begin to feel health effects; sensitive groups should avoid prolonged outdoor exertion."
    ),
    VERY_UNHEALTHY(
        201..300
        , "Very unhealthy"
        , "Health alert: everyone may experience more serious health effects. Limit time outdoors."
    ),
    HAZARDOUS(
        301..Int.MAX_VALUE
        , "Hazardous"
        , "Health warning of emergency conditions: everyone should avoid outdoor exertion."
    );

    companion object {
        fun fromUsAqi(
            aqi: Int
        ): AqiCategory = entries.firstOrNull { aqi in it.range } ?: GOOD
    }
}
