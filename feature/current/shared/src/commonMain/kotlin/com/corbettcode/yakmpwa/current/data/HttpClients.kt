package com.corbettcode.yakmpwa.current.data

import io.ktor.client.HttpClient
import kotlinx.serialization.json.Json

/** One client per process: Ktor clients hold connection pools and are meant to be shared. */
internal val sharedHttpClient: HttpClient by lazy { HttpClient() }

internal val lenientJson = Json { ignoreUnknownKeys = true }
