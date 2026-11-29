package com.corbettcode.yakmpwa.current.domain

enum class UnitSystem(
    val temperatureSymbol: String
    , val windSpeedSymbol: String
    , val precipitationSymbol: String
) {
    METRIC(
        temperatureSymbol = "°C"
        , windSpeedSymbol = "km/h"
        , precipitationSymbol = "mm"
    ),
    IMPERIAL(
        temperatureSymbol = "°F"
        , windSpeedSymbol = "mph"
        , precipitationSymbol = "in"
    );

    companion object {
        val DEFAULT = IMPERIAL
    }
}
