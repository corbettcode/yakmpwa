package com.corbettcode.yakmpwa.ui

import com.corbettcode.yakmpwa.core.ui.Feature
import com.corbettcode.yakmpwa.current.CurrentFeature
import org.koin.core.module.Module

val features: List<Feature> = listOf(CurrentFeature)

/** Koin modules of the slices, loaded by [App]. */
val koinModules: List<Module> = listOf()
