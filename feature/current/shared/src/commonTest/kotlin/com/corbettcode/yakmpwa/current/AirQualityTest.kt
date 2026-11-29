package com.corbettcode.yakmpwa.current

import com.corbettcode.yakmpwa.current.data.AirQualityResponseDto
import com.corbettcode.yakmpwa.current.data.lenientJson
import com.corbettcode.yakmpwa.current.data.toDomain
import com.corbettcode.yakmpwa.current.domain.AqiCategory
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class AirQualityTest : StringSpec({
    "maps an Open-Meteo air quality response" {
        val airQuality = lenientJson
            .decodeFromString<AirQualityResponseDto>(
                """
                {"current": {"time": "2026-11-29T18:00", "interval": 3600, "us_aqi": 51, "pm2_5": 18.6,
                  "pm10": 18.7, "ozone": 2.0, "nitrogen_dioxide": 60.5, "sulphur_dioxide": 5.2,
                  "carbon_monoxide": 293.0}}
                """
            )
            .toDomain()

        airQuality.usAqi shouldBe 51
        airQuality.category shouldBe AqiCategory.MODERATE
        airQuality.pm25 shouldBe 18.6
        airQuality.carbonMonoxide shouldBe 293.0
    }

    "leaves pollutants the model doesn't cover as null" {
        val airQuality = lenientJson
            .decodeFromString<AirQualityResponseDto>("""{"current": {"time": "2026-11-30T12:00", "us_aqi": 16}}""")
            .toDomain()

        airQuality.category shouldBe AqiCategory.GOOD
        airQuality.ozone shouldBe null
    }

    "fails when there is no index for the location" {
        shouldThrow<IllegalStateException> {
            lenientJson
                .decodeFromString<AirQualityResponseDto>("""{"current": {"time": "2026-11-30T12:00"}}""")
                .toDomain()
        }
    }

    "places each AQI value in its EPA band" {
        AqiCategory.fromUsAqi(0) shouldBe AqiCategory.GOOD
        AqiCategory.fromUsAqi(50) shouldBe AqiCategory.GOOD
        AqiCategory.fromUsAqi(101) shouldBe AqiCategory.UNHEALTHY_FOR_SENSITIVE_GROUPS
        AqiCategory.fromUsAqi(300) shouldBe AqiCategory.VERY_UNHEALTHY
        AqiCategory.fromUsAqi(420) shouldBe AqiCategory.HAZARDOUS
    }
})
