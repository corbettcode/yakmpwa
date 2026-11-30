package com.corbettcode.yakmpwa.current.data

import com.corbettcode.yakmpwa.current.domain.CurrentWeather
import com.corbettcode.yakmpwa.current.domain.DailyForecast
import com.corbettcode.yakmpwa.current.domain.HourlyForecast
import com.corbettcode.yakmpwa.current.domain.LocalForecast
import com.corbettcode.yakmpwa.current.domain.Location
import com.corbettcode.yakmpwa.current.domain.UnitSystem
import com.corbettcode.yakmpwa.current.domain.WeatherCondition
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private const val HOURS_AHEAD = 24

@Serializable
internal data class OpenMeteoForecastDto(
    val current: CurrentDto
    , val hourly: HourlyDto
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

/** Open-Meteo sends forecasts as parallel arrays; values can be null where a model has no data. */
@Serializable
internal data class HourlyDto(
    val time: List<String>
    , @SerialName("temperature_2m") val temperature: List<Double?>
    , @SerialName("weather_code") val weatherCode: List<Int?>
    , @SerialName("is_day") val isDay: List<Int?>
    , @SerialName("precipitation_probability") val precipitationProbability: List<Int?>
)

@Serializable
internal data class DailyDto(
    val time: List<String>
    , @SerialName("weather_code") val weatherCode: List<Int?>
    , @SerialName("temperature_2m_max") val temperatureMax: List<Double?>
    , @SerialName("temperature_2m_min") val temperatureMin: List<Double?>
    , @SerialName("precipitation_probability_max") val precipitationProbabilityMax: List<Int?>
    , val sunrise: List<String?>
    , val sunset: List<String?>
)

internal fun OpenMeteoForecastDto.toDomain(
    location: Location
    , units: UnitSystem
): CurrentWeather {
    val daily = daily.toDomain()
    val today = daily.first()
    val observedAt = LocalDateTime.parse(current.time)
    return CurrentWeather(
        location = location
        , units = units
        , observedAt = observedAt
        , condition = WeatherCondition.fromWmoCode(current.weatherCode)
        , isDay = current.isDay == 1
        , temperature = current.temperature
        , apparentTemperature = current.apparentTemperature
        , todayHigh = today.high
        , todayLow = today.low
        , relativeHumidity = current.relativeHumidity
        , precipitation = current.precipitation
        , cloudCover = current.cloudCover
        , surfacePressureHpa = current.surfacePressure
        , windSpeed = current.windSpeed
        , windGusts = current.windGusts
        , windDirectionDegrees = current.windDirection
        , forecast = LocalForecast(
            hourly = hourly.toDomain(startingAt = observedAt)
            , daily = daily
        )
    )
}

/** The next [HOURS_AHEAD] hours, starting with the hour the current reading falls in. */
private fun HourlyDto.toDomain(
    startingAt: LocalDateTime
): List<HourlyForecast> {
    val currentHour = LocalDateTime(startingAt.date, LocalTime(startingAt.hour, 0))
    return time
        .indices
        .mapNotNull { i ->
            HourlyForecast(
                time = LocalDateTime.parse(time[i])
                , condition = WeatherCondition.fromWmoCode(weatherCode[i] ?: return@mapNotNull null)
                , isDay = isDay[i] == 1
                , temperature = temperature[i] ?: return@mapNotNull null
                , precipitationProbability = precipitationProbability[i]
            )
        }
        .filter { it.time >= currentHour }
        .take(HOURS_AHEAD)
}

private fun DailyDto.toDomain(): List<DailyForecast> = time
    .indices
    .mapNotNull { i ->
        val sunrise = sunrise[i]?.let(LocalDateTime::parse)
        val sunset = sunset[i]?.let(LocalDateTime::parse)
        // Polar night and midnight sun both come back as sunrise == sunset == 00:00.
        val crossesHorizon = sunrise != null && sunset != null && sunset > sunrise
        DailyForecast(
            date = LocalDate.parse(time[i])
            , condition = WeatherCondition.fromWmoCode(weatherCode[i] ?: return@mapNotNull null)
            , high = temperatureMax[i] ?: return@mapNotNull null
            , low = temperatureMin[i] ?: return@mapNotNull null
            , precipitationProbability = precipitationProbabilityMax[i]
            , sunrise = sunrise.takeIf { crossesHorizon }
            , sunset = sunset.takeIf { crossesHorizon }
        )
    }
