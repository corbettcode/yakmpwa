package com.corbettcode.yakmpwa.current.domain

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
