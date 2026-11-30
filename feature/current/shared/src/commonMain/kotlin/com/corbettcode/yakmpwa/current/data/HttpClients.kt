package com.corbettcode.yakmpwa.current.data

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import kotlinx.serialization.json.Json

private const val CONNECT_TIMEOUT_MILLIS = 15_000L
private const val SOCKET_TIMEOUT_MILLIS = 20_000L
private const val REQUEST_TIMEOUT_MILLIS = 30_000L
private const val MAX_RETRIES = 2

/** One client per process: Ktor clients hold connection pools and are meant to be shared. */
internal val sharedHttpClient: HttpClient by lazy {
    HttpClient {
        install(HttpTimeout) {
            connectTimeoutMillis = CONNECT_TIMEOUT_MILLIS
            socketTimeoutMillis = SOCKET_TIMEOUT_MILLIS
            requestTimeoutMillis = REQUEST_TIMEOUT_MILLIS
        }
        // Mobile networks drop idle pooled connections silently, so the first read on one can stall until the
        // socket timeout; a retry opens a fresh connection. Ktor skips timeouts unless retryOnTimeout is set.
        install(HttpRequestRetry) {
            retryOnServerErrors(maxRetries = MAX_RETRIES)
            retryOnException(
                maxRetries = MAX_RETRIES
                , retryOnTimeout = true
            )
            exponentialDelay()
        }
    }
}

internal val lenientJson = Json { ignoreUnknownKeys = true }
