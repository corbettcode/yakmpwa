package com.corbettcode.yakmpwa.current.data

import com.corbettcode.yakmpwa.current.domain.CurrentWeather
import com.corbettcode.yakmpwa.current.domain.Location
import com.corbettcode.yakmpwa.current.domain.UnitSystem
import com.corbettcode.yakmpwa.current.domain.WeatherCondition
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class OpenMeteoForecastDto(
    val current: CurrentDto
    , val daily: DailyDto
)

@Serializable
internal data class CurrentDto(
    val time: String
    , @SerialName("temperature_2m") val temperature: Double
    , @SerialName("apparent_temperature") val apparentTemperature: Double
    , @SerialName("relative_humidity_2m") val relativeHumidity: Int
    , @SerialName("is_day") val isDay: Int
    , val precipitation: Double
    , @SerialName("weather_code") val weatherCode: Int
    , @SerialName("cloud_cover") val cloudCover: Int
    , @SerialName("surface_pressure") val surfacePressure: Double
    , @SerialName("wind_speed_10m") val windSpeed: Double
    , @SerialName("wind_direction_10m") val windDirection: Int
    , @SerialName("wind_gusts_10m") val windGusts: Double
)

@Serializable
internal data class DailyDto(
    @SerialName("temperature_2m_max") val temperatureMax: List<Double>
    , @SerialName("temperature_2m_min") val temperatureMin: List<Double>
)

internal fun OpenMeteoForecastDto.toDomain(
    location: Location
    , units: UnitSystem
): CurrentWeather = CurrentWeather(
    location = location
    , units = units
    , observedAt = current.time
    , condition = WeatherCondition.fromWmoCode(current.weatherCode)
    , isDay = current.isDay == 1
    , temperature = current.temperature
    , apparentTemperature = current.apparentTemperature
    , todayHigh = daily.temperatureMax.first()
    , todayLow = daily.temperatureMin.first()
    , relativeHumidity = current.relativeHumidity
    , precipitation = current.precipitation
    , cloudCover = current.cloudCover
    , surfacePressureHpa = current.surfacePressure
    , windSpeed = current.windSpeed
    , windGusts = current.windGusts
    , windDirectionDegrees = current.windDirection
)
