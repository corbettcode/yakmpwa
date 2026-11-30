package com.corbettcode.yakmpwa.precipitation

import androidx.compose.runtime.Composable
import com.corbettcode.yakmpwa.core.location.PreferenceSelectedLocationRepository
import com.corbettcode.yakmpwa.core.location.SelectedLocation
import com.corbettcode.yakmpwa.core.ui.Feature
import com.corbettcode.yakmpwa.precipitation.data.OpenMeteoPrecipitationRepository
import com.corbettcode.yakmpwa.precipitation.domain.GetPrecipitationGridUseCase
import com.corbettcode.yakmpwa.precipitation.presentation.PrecipitationMapScreen

object PrecipitationMapFeature : Feature {
    override val title = "Precipitation Map"
    private val getGrid by lazy {
        GetPrecipitationGridUseCase(OpenMeteoPrecipitationRepository())
    }
    // Reads the same stored choice the Current tab writes, so every tab shows the same place.
    private val selectedLocation by lazy {
        SelectedLocation(PreferenceSelectedLocationRepository())
    }
    @Composable override fun Content() = PrecipitationMapScreen(
        getGrid = getGrid
        , selectedLocation = selectedLocation
    )
}
