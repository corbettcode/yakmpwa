package com.corbettcode.yakmpwa.app.desktop

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import com.corbettcode.yakmpwa.ui.App
import java.io.File
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import org.jetbrains.skia.EncodedImageFormat

private const val WIDTH_DP = 412
private const val DENSITY = 2f
private val FRAME_INTERVAL = 100.milliseconds

/** The app loads live data, so frames are rendered for a while to let the requests finish before the final one. */
private val SETTLE_TIME = 10.seconds

private class Shot(
    val output: File
    , val scene: ImageComposeScene
)

/**
 * Renders the real app offscreen (no window or display needed) and writes PNGs. Each argument is
 * `<output.png>=<height in dp>`; all shots render side by side in one run, so they show the same data.
 */
@OptIn(ExperimentalComposeUiApi::class)
fun main(
    args: Array<String>
) {
    require(args.isNotEmpty()) { "usage: Screenshot <output.png>=<heightDp> ..." }
    val shots = args.map { arg ->
        val (path, heightDp) = arg.split('=')
        Shot(
            output = File(path)
            , scene = ImageComposeScene(
                width = (WIDTH_DP * DENSITY).toInt()
                , height = (heightDp.toInt() * DENSITY).toInt()
                , density = Density(DENSITY)
            ) {
                App()
            }
        )
    }
    var elapsed = 0.milliseconds
    while (elapsed < SETTLE_TIME) {
        shots.forEach { it.scene.render(elapsed.inWholeNanoseconds) }
        Thread.sleep(FRAME_INTERVAL.inWholeMilliseconds)
        elapsed += FRAME_INTERVAL
    }
    shots.forEach { shot ->
        val png = shot.scene
            .render(elapsed.inWholeNanoseconds)
            .encodeToData(EncodedImageFormat.PNG)
        shot.output.parentFile.mkdirs()
        shot.output.writeBytes(requireNotNull(png) { "PNG encoding failed" }.bytes)
        shot.scene.close()
        println("Wrote ${shot.output.absolutePath}")
    }
}
