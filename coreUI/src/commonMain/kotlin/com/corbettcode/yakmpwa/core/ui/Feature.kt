package com.corbettcode.yakmpwa.core.ui

import androidx.compose.runtime.Composable

/** A vertical slice's entry point into the app shell. */
interface Feature {
    val title: String
    @Composable fun Content()
}