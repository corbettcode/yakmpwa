package com.corbettcode.yakmpwa.ui

import com.corbettcode.yakmpwa.core.ui.Feature
import com.corbettcode.yakmpwa.current.CurrentFeature
import com.corbettcode.yakmpwa.history.LastTenDaysFeature
import com.corbettcode.yakmpwa.precipitation.PrecipitationMapFeature
import org.koin.core.module.Module

/**
 * Ordered collection of feature entry points exposed by the app shell.
 *
 * The list order defines the tab order and the initially selected feature.
 */
val features: List<Feature> = listOf(
    CurrentFeature
    , LastTenDaysFeature
    , PrecipitationMapFeature
)

/** Koin modules of the slices, loaded by [App]. */
val koinModules: List<Module> = listOf()
