package com.example.zombieknight.desktop

import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.example.zombieknight.game.Assets
import com.example.zombieknight.game.Entity
import com.example.zombieknight.game.Input
import com.example.zombieknight.game.SoundLoader
import com.example.zombieknight.game.StubSound
import com.example.zombieknight.game.World
import com.example.zombieknight.ui.GameScreen
import kotlinx.coroutines.Dispatchers
import org.jetbrains.skia.EncodedImageFormat
import java.io.File

/**
 * Zombie Knight as a Windows (or Mac, or Linux) window. The game package and the screen
 * are the Android app's, compiled straight from its folders; this file only opens a
 * window around them and installs the desktop texture, font and sound loaders.
 *
 *   gradlew :desktop:run                       play, with the keyboard or the mouse
 *   gradlew :desktop:run --args="--silent"     no audio (a lab machine with no sound device)
 *   gradlew :desktop:run --args=--screenshot=shot.png
 *                                              no window: run the game off-screen for two
 *                                              seconds and save a frame -- the self-check
 */
fun main(args: Array<String>) {
    Assets.soundLoader = if ("--silent" in args) SoundLoader { _, _ -> StubSound() } else DesktopSounds()

    // --screenshot=shot.png (one argument, which gradlew's --args= passes through cleanly)
    // or --screenshot shot.png.
    val shotIndex = args.indexOfFirst { it.startsWith("--screenshot") }
    if (shotIndex >= 0) {
        val path = args[shotIndex].substringAfter("=", "").ifEmpty { args.getOrElse(shotIndex + 1) { "zombie-knight.png" } }
        screenshot(File(path))
        return
    }

    application {
        val input = remember { Input() }
        val world = remember { World(input) }
        Window(
            onCloseRequest = ::exitApplication,
            title = "Zombie Knight",
            state = rememberWindowState(size = DpSize(1296.dp, 780.dp)),
        ) {
            GameScreen(world, input, remember { ResourceTextures() }, remember { desktopFonts() })
        }
    }
}

/**
 * Renders the running game off-screen and writes one frame as a PNG. The scene's clock is
 * ours to advance, so the loop ticks exactly as it would on screen: Enter is pressed,
 * then 150 frames at 60 a second, long enough for the knight to land.
 */
@OptIn(ExperimentalComposeUiApi::class)
private fun screenshot(out: File) {
    val input = Input()
    val world = World(input)
    val textures = ResourceTextures()
    val scene = ImageComposeScene(
        width = Entity.WINDOW_WIDTH.toInt(),
        height = Entity.WINDOW_HEIGHT.toInt(),
        density = Density(1f),
        coroutineContext = Dispatchers.Unconfined,
    ) {
        GameScreen(world, input, textures, desktopFonts())
    }
    val frameNanos = 1_000_000_000L / 60
    var now = 0L
    scene.render(now)
    Thread.sleep(1500)               // the pictures decode and the level is painted on a background thread
    world.game.resume()              // Enter
    repeat(150) {
        now += frameNanos
        scene.render(now)
    }
    val png = scene.render(now).encodeToData(EncodedImageFormat.PNG)
        ?: error("could not encode the frame")
    out.writeBytes(png.bytes)
    scene.close()
    println("wrote ${out.absolutePath}  score=${world.game.score} health=${world.player.health} knight=${world.player.pos}")
}
