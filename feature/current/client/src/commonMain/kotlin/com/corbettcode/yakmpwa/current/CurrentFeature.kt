package com.corbettcode.yakmpwa.current

import androidx.compose.runtime.Composable
import com.corbettcode.yakmpwa.core.location.PreferenceSelectedLocationRepository
import com.corbettcode.yakmpwa.core.location.SelectedLocation
import com.corbettcode.yakmpwa.core.ui.Feature
import com.corbettcode.yakmpwa.current.data.OpenMeteoAirQualityRepository
import com.corbettcode.yakmpwa.current.data.OpenMeteoCurrentWeatherRepository
import com.corbettcode.yakmpwa.current.data.OpenMeteoGeocodingRepository
import com.corbettcode.yakmpwa.current.domain.GetAirQualityUseCase
import com.corbettcode.yakmpwa.current.domain.GetCurrentWeatherUseCase
import com.corbettcode.yakmpwa.current.domain.SearchLocationsUseCase
import com.corbettcode.yakmpwa.current.presentation.CurrentForecastScreen

object CurrentFeature : Feature {
    override val title = "Current & Forecast"
    private val getWeather by lazy {
        GetCurrentWeatherUseCase(OpenMeteoCurrentWeatherRepository())
    }
    private val getAirQuality by lazy {
        GetAirQualityUseCase(OpenMeteoAirQualityRepository())
    }
    private val searchLocations by lazy {
        SearchLocationsUseCase(OpenMeteoGeocodingRepository())
    }
    private val selectedLocation by lazy {
        SelectedLocation(PreferenceSelectedLocationRepository())
    }

    /**
     * Renders the current weather screen for the selected location.
     *
     * Delegates the UI to [CurrentForecastScreen], providing the use cases required to load
     * current weather, load air quality, search locations, and manage the selected
     * location.
     */
    @Composable override fun Content() = CurrentForecastScreen(
        getWeather = getWeather
        , getAirQuality = getAirQuality
        , searchLocations = searchLocations
        , selectedLocation = selectedLocation
    )
}
