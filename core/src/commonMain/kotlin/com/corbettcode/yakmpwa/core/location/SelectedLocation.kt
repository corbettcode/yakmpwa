package com.corbettcode.yakmpwa.core.location

import com.corbettcode.yakmpwa.core.weather.Location

/** Which location the home screen shows: the user's saved choice, falling back to [Location.DEFAULT]. */
class SelectedLocation(
    private val repository: SelectedLocationRepository
) {
    fun current(): Location = repository.load() ?: Location.DEFAULT

    fun select(
        location: Location
    ) = repository.save(location)

    fun resetToDefault(): Location {
        repository.clear()
        return Location.DEFAULT
    }
}
