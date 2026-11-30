package com.corbettcode.yakmpwa.current.data

import com.corbettcode.yakmpwa.core.network.lenientJson
import com.corbettcode.yakmpwa.core.network.sharedHttpClient
import com.corbettcode.yakmpwa.core.weather.Location
import com.corbettcode.yakmpwa.current.domain.AirQuality
import com.corbettcode.yakmpwa.current.domain.AirQualityRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class AirQualityResponseDto(
    val current: CurrentAirQualityDto
)

@Serializable
internal data class CurrentAirQualityDto(
    val time: String
    , @SerialName("us_aqi") val usAqi: Int? = null
    , @SerialName("pm2_5") val pm25: Double? = null
    , val pm10: Double? = null
    , val ozone: Double? = null
    , @SerialName("nitrogen_dioxide") val nitrogenDioxide: Double? = null
    , @SerialName("sulphur_dioxide") val sulphurDioxide: Double? = null
    , @SerialName("carbon_monoxide") val carbonMonoxide: Double? = null
)

internal fun AirQualityResponseDto.toDomain(): AirQuality = AirQuality(
    observedAt = current.time
    , usAqi = checkNotNull(current.usAqi) {
        "No air quality index is available for this location"
    }
    , pm25 = current.pm25
    , pm10 = current.pm10
    , ozone = current.ozone
    , nitrogenDioxide = current.nitrogenDioxide
    , sulphurDioxide = current.sulphurDioxide
    , carbonMonoxide = current.carbonMonoxide
)

class OpenMeteoAirQualityRepository(
    private val client: HttpClient = sharedHttpClient
) : AirQualityRepository {
    override suspend fun current(
        location: Location
    ): AirQuality {
        val response = client.get(AIR_QUALITY_URL) {
            parameter("latitude", location.latitude)
            parameter("longitude", location.longitude)
            parameter("current", CURRENT_FIELDS)
            parameter("timezone", "auto")
        }
        val body = response.bodyAsText()
        check(response.status.isSuccess()) {
            "Open-Meteo air quality request failed (${response.status.value}): $body"
        }
        return lenientJson
            .decodeFromString<AirQualityResponseDto>(body)
            .toDomain()
    }

    companion object {
        private const val AIR_QUALITY_URL = "https://air-quality-api.open-meteo.com/v1/air-quality"
        private const val CURRENT_FIELDS =
            "us_aqi,pm2_5,pm10,ozone,nitrogen_dioxide,sulphur_dioxide,carbon_monoxide"
    }
}
