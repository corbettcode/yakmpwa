package com.corbettcode.yakmpwa.current.domain

interface SelectedLocationRepository {
    /** The user's saved choice, or null if they never picked one (or it can no longer be read). */
    fun load(): Location?

    fun save(
        location: Location
    )

    fun clear()
}
