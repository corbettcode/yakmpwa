package com.corbettcode.yakmpwa.core.logging

import co.touchlab.kermit.Logger

object AppLogger {
    fun d(
        message: () -> String
    ) = Logger
        .withTag("App")
        .d {
            message()
        }
}