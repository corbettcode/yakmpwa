package com.corbettcode.yakmpwa.history.data

import com.corbettcode.yakmpwa.core.weather.Location
import com.corbettcode.yakmpwa.core.weather.UnitSystem
import com.corbettcode.yakmpwa.core.weather.WeatherCondition
import com.corbettcode.yakmpwa.history.domain.PastDay
import com.corbettcode.yakmpwa.history.domain.RecentWeather
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class OpenMeteoRecentDto(
    val daily: RecentDailyDto
)

@Serializable
internal data class RecentDailyDto(
    val time: List<String>
    , @SerialName("weather_code") val weatherCode: List<Int?>
    , @SerialName("temperature_2m_max") val temperatureMax: List<Double?>
    , @SerialName("temperature_2m_min") val temperatureMin: List<Double?>
    , @SerialName("precipitation_sum") val precipitationSum: List<Double?>
    , @SerialName("wind_speed_10m_max") val windSpeedMax: List<Double?>
)

internal fun OpenMeteoRecentDto.toDomain(
    location: Location
    , units: UnitSystem
): RecentWeather = RecentWeather(
    location = location
    , units = units
    , days = daily
        .time
        .indices
        .mapNotNull { i ->
            PastDay(
                date = LocalDate.parse(daily.time[i])
                , condition = WeatherCondition.fromWmoCode(daily.weatherCode[i] ?: return@mapNotNull null)
                , high = daily.temperatureMax[i] ?: return@mapNotNull null
                , low = daily.temperatureMin[i] ?: return@mapNotNull null
                , precipitation = daily.precipitationSum[i]
                , maxWindSpeed = daily.windSpeedMax[i]
            )
        }
)
