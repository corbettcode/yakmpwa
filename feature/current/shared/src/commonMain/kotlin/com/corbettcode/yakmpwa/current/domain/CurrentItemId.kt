@file:OptIn(ExperimentalUuidApi::class)

package com.corbettcode.yakmpwa.current.domain

import kotlin.jvm.JvmInline
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * Identity of a [CurrentItem]: a UUID version 7. Its leading bits are a millisecond timestamp,
 * so ids sort by creation time (also in their string form).
 */
@JvmInline
value class CurrentItemId(
    val value: Uuid
) {
    override fun toString() = value.toString()

    companion object {
        /** A new, time-ordered id. */
        fun generate() = CurrentItemId(Uuid.generateV7())

        /** Parses the hex-and-dash form; throws IllegalArgumentException if [text] is not a UUID. */
        fun parse(
            text: String
        ) = CurrentItemId(Uuid.parse(text))

        /** Parses the hex-and-dash form; null if [text] is not a UUID. */
        fun parseOrNull(
            text: String
        ) = Uuid
            .parseOrNull(text)
            ?.let(::CurrentItemId)
    }
}