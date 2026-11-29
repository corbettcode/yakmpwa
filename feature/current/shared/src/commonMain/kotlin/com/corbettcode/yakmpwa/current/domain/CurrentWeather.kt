package com.corbettcode.yakmpwa.current.domain

data class CurrentWeather(
    val location: Location
    , val units: UnitSystem
    , val observedAt: String
    , val condition: WeatherCondition
    , val isDay: Boolean
    , val temperature: Double
    , val apparentTemperature: Double
    , val todayHigh: Double
    , val todayLow: Double
    , val relativeHumidity: Int
    , val precipitation: Double
    , val cloudCover: Int
    , val surfacePressureHpa: Double
    , val windSpeed: Double
    , val windGusts: Double
    , val windDirectionDegrees: Int
    , val forecast: LocalForecast
)
