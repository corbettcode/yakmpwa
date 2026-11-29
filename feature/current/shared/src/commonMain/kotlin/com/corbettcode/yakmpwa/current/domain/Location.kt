package com.corbettcode.yakmpwa.current.domain

data class Location(
    val name: String
    , val latitude: Double
    , val longitude: Double
) {
    companion object {
        val DEFAULT = Location(
            name = "New York, NY"
            , latitude = 40.7128
            , longitude = -74.0060
        )
    }
}
