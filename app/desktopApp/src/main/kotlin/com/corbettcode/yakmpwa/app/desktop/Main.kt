package com.corbettcode.yakmpwa.app.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.corbettcode.yakmpwa.ui.App

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication
        , title = "yakmpwa"
    ) { App() }
}