package com.example.zombieknight.desktop

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.loadImageBitmap
import androidx.compose.ui.res.useResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.platform.Font
import com.example.zombieknight.game.Sound
import com.example.zombieknight.game.SoundLoader
import com.example.zombieknight.game.StubSound
import com.example.zombieknight.game.Texture
import com.example.zombieknight.ui.GameFonts
import com.example.zombieknight.ui.TextureStore
import java.util.concurrent.ConcurrentHashMap
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip

// The desktop side of the asset registry: the same three jobs AndroidAssets.kt does on a
// phone, done with the JDK instead. Pictures and sounds come off the classpath, where the
// build put the app module's res/drawable-nodpi and assets folders.

/** Decodes each picture once, by its name ("player_run_3" is player_run_3.png on the classpath), and keeps it. Safe to fill from a background thread. */
class ResourceTextures : TextureStore {
    private val cache = ConcurrentHashMap<String, ImageBitmap>()

    override fun get(path: Texture): ImageBitmap? = cache[path] ?: load(path)

    private fun load(name: String): ImageBitmap? = try {
        useResource("$name.png") { loadImageBitmap(it) }.also { cache[name] = it }
    } catch (e: Exception) {
        null
    }

    override fun preload(paths: List<Texture>) {
        for (p in paths) get(p)
    }
}

/** The two fonts, from the classpath. */
fun desktopFonts() = GameFonts(
    pixel = FontFamily(Font(resource = "pixel.ttf")),
    title = FontFamily(Font(resource = "poultrygeist.ttf")),
)

/**
 * Sounds through javax.sound.sampled. Each wav is read once; a small pool of Clips per
 * wav lets a few copies overlap (a zombie's hit under the knight's) without opening a
 * mixer line for every zombie that ever spawns. The music is one looping Clip.
 * If the machine has no audio device at all, every sound quietly becomes a StubSound.
 */
class DesktopSounds : SoundLoader {
    private class Sample(val format: AudioFormat, val bytes: ByteArray)

    private val samples = HashMap<String, Sample?>()
    private val pools = HashMap<String, MutableList<Clip>>()
    private val maxClipsPerSample = 3

    override fun load(path: String, loop: Boolean): Sound {
        val sample = sample(path) ?: return StubSound()
        return if (loop) Music(sample) else Effect(path, sample)
    }

    private fun sample(path: String): Sample? = samples.getOrPut(path) {
        try {
            val stream = Thread.currentThread().contextClassLoader.getResourceAsStream(path) ?: return@getOrPut null
            AudioSystem.getAudioInputStream(stream.buffered()).use { audio ->
                Sample(audio.format, audio.readAllBytes())
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun newClip(sample: Sample): Clip? = try {
        AudioSystem.getClip().apply { open(sample.format, sample.bytes, 0, sample.bytes.size) }
    } catch (e: Exception) {
        null
    }

    private inner class Effect(private val path: String, private val sample: Sample) : Sound {
        private var started = false
        override fun play() {
            val pool = pools.getOrPut(path) { mutableListOf() }
            val clip = pool.firstOrNull { !it.isRunning }
                ?: (if (pool.size < maxClipsPerSample) newClip(sample)?.also { pool.add(it) } else pool.first())
                ?: return
            clip.stop()
            clip.framePosition = 0
            clip.start()
            started = true
        }
        override fun stop() {
            pools[path]?.forEach { it.stop() }
            started = false
        }
        override fun pause() {}
        override fun resume() {}
        override val playing get() = started
    }

    private inner class Music(sample: Sample) : Sound {
        private val clip = newClip(sample)
        private var started = false
        override fun play() {
            clip?.apply {
                stop()
                framePosition = 0
                loop(Clip.LOOP_CONTINUOUSLY)
            }
            started = true
        }
        override fun stop() {
            clip?.apply {
                stop()
                framePosition = 0
            }
            started = false
        }
        override fun pause() {
            clip?.stop()
        }
        override fun resume() {
            clip?.loop(Clip.LOOP_CONTINUOUSLY)
        }
        override val playing get() = started
    }
}
