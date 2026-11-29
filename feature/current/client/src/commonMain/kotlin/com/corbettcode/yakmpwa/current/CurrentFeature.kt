package com.corbettcode.yakmpwa.current

import androidx.compose.runtime.Composable
import com.corbettcode.yakmpwa.core.ui.Feature
import com.corbettcode.yakmpwa.current.data.OpenMeteoCurrentWeatherRepository
import com.corbettcode.yakmpwa.current.domain.GetCurrentWeatherUseCase
import com.corbettcode.yakmpwa.current.presentation.CurrentScreen

object CurrentFeature : Feature {
    override val title = "Current"
    private val getWeather by lazy {
        GetCurrentWeatherUseCase(OpenMeteoCurrentWeatherRepository())
    }
    @Composable override fun Content() = CurrentScreen(getWeather)
}
