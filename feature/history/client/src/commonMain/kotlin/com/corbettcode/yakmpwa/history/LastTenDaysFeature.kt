package com.corbettcode.yakmpwa.history

import androidx.compose.runtime.Composable
import com.corbettcode.yakmpwa.core.location.PreferenceSelectedLocationRepository
import com.corbettcode.yakmpwa.core.location.SelectedLocation
import com.corbettcode.yakmpwa.core.ui.Feature
import com.corbettcode.yakmpwa.history.data.OpenMeteoRecentWeatherRepository
import com.corbettcode.yakmpwa.history.domain.GetRecentWeatherUseCase
import com.corbettcode.yakmpwa.history.presentation.LastTenDaysScreen

object LastTenDaysFeature : Feature {
    override val title = "Last ${OpenMeteoRecentWeatherRepository.PAST_DAYS} Days"
    private val getRecentWeather by lazy {
        GetRecentWeatherUseCase(OpenMeteoRecentWeatherRepository())
    }
    // Reads the same stored choice the Current tab writes, so both tabs show the same place.
    private val selectedLocation by lazy {
        SelectedLocation(PreferenceSelectedLocationRepository())
    }
    @Composable override fun Content() = LastTenDaysScreen(
        getRecentWeather = getRecentWeather
        , selectedLocation = selectedLocation
    )
}
