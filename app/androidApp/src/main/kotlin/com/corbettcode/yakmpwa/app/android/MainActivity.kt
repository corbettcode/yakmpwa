package com.corbettcode.yakmpwa.app.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.corbettcode.yakmpwa.core.storage.installPreferenceStore
import com.corbettcode.yakmpwa.ui.App

class MainActivity : ComponentActivity() {
    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)
        installPreferenceStore(this)
        setContent { App() }
    }
}