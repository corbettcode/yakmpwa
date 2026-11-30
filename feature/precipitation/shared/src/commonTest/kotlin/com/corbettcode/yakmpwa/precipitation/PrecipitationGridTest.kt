package com.corbettcode.yakmpwa.precipitation

import com.corbettcode.yakmpwa.core.DomainError
import com.corbettcode.yakmpwa.core.network.lenientJson
import com.corbettcode.yakmpwa.core.weather.Location
import com.corbettcode.yakmpwa.precipitation.data.PointForecastDto
import com.corbettcode.yakmpwa.precipitation.data.toDomain
import com.corbettcode.yakmpwa.precipitation.domain.GetPrecipitationGridUseCase
import com.corbettcode.yakmpwa.precipitation.domain.GridSpec
import com.corbettcode.yakmpwa.precipitation.domain.PrecipitationGrid
import com.corbettcode.yakmpwa.precipitation.domain.PrecipitationRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.datetime.LocalDateTime

private val SPEC = GridSpec(Location.DEFAULT, size = 3, spanKm = 222.4)

/** Three hours for a 3x3 grid: dry, then rain reaching the centre (index 4) in hour two; one value is null. */
private val SAMPLE_RESPONSE = (0 until 9).joinToString(prefix = "[", postfix = "]") { point ->
    val hourTwo = if (point == 4) "1.2" else "0.0"
    val hourThree = if (point == 8) "null" else "0.4"
    """
    {"latitude": 0, "longitude": 0, "hourly": {
      "time": ["2026-11-30T14:00", "2026-11-30T15:00", "2026-11-30T16:00"],
      "precipitation": [0.0, $hourTwo, $hourThree]
    }}
    """
}

class PrecipitationGridTest : StringSpec({
    "lays the grid out north to south, west to east, square on the ground" {
        val points = SPEC.points()

        points.size shouldBe 9
        // 222.4 km over two steps is one degree of latitude per step.
        points[0].first shouldBe (Location.DEFAULT.latitude + 1.0 plusOrMinus 1e-9)
        points[8].first shouldBe (Location.DEFAULT.latitude - 1.0 plusOrMinus 1e-9)
        points[4].first shouldBe (Location.DEFAULT.latitude plusOrMinus 1e-9)
        points[4].second shouldBe (Location.DEFAULT.longitude plusOrMinus 1e-9)
        // At ~40.7°N a degree of longitude is ~0.76 of a degree of latitude, so the step widens.
        (points[5].second - points[4].second) shouldBe (1.319 plusOrMinus 0.01)
    }

    "maps the multi-location response into hourly frames" {
        val grid = lenientJson
            .decodeFromString<List<PointForecastDto>>(SAMPLE_RESPONSE)
            .toDomain(SPEC)

        grid.hours.first() shouldBe LocalDateTime(2026, 11, 30, 14, 0)
        grid.frames.size shouldBe 3
        grid.frames[1][4] shouldBe 1.2
        grid.frames[2][8] shouldBe 0.0
        grid.firstWetHourAtCenter() shouldBe 1
        grid.wetHoursAtCenterFrom(1) shouldBe 2
        grid.isDryEverywhere() shouldBe false
    }

    "reports a dry outlook when nothing reaches the threshold" {
        val dry = PrecipitationGrid(SPEC, listOf(LocalDateTime(2026, 11, 30, 14, 0)), listOf(List(9) { 0.05 }))

        dry.firstWetHourAtCenter() shouldBe null
        dry.isDryEverywhere() shouldBe true
    }

    "wraps repository failures in a DomainError" {
        val failing = object : PrecipitationRepository {
            override suspend fun grid(
                spec: GridSpec
            ): PrecipitationGrid = error("offline")
        }

        GetPrecipitationGridUseCase(failing)()
            .leftOrNull()
            .shouldBeInstanceOf<DomainError.Unexpected>()
            .message shouldBe "offline"
    }
})
