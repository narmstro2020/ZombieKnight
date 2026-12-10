package com.example.zombieknight

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.example.zombieknight.game.HudState
import com.example.zombieknight.game.Input
import com.example.zombieknight.game.World
import com.example.zombieknight.ui.GameScreen
import com.example.zombieknight.ui.Hud
import com.example.zombieknight.ui.Overlay
import com.example.zombieknight.ui.Stage
import com.example.zombieknight.ui.TouchHints

@Preview(name = "Title screen", widthDp = 640, heightDp = 368, showBackground = true)
@Composable
private fun TitlePreview() {
    val content = LocalContext.current
    val input = remember { Input() }
}

@Preview(name = "Playing", widthDp = 640, heightDp = 368, showBackground = true)
@Composable
private fun PlayingPreview() {
    val context = LocalContext.current
    val input = remember { Input() }
    val world = remember {
        World(input).also { w ->
            w.game.resume()                  // off the title screen
            repeat(130) { w.step() }         // long enough for the knight to land
        }
    }
    GameScreen(world, input, remember { DrawableTextures(context) }, rememberGameFonts())
}

@Preview(name = "HUD only", widthDp = 640, heightDp = 368, showBackground = true)
@Composable
private fun HudPreview() {
    val fonts = rememberGameFonts()
    Stage { scale ->
        Hud(HudState(score = 1250, health = 60, night = 3, sunrise = 17, paused = false, mainText = "", subText = ""), scale, fonts)
        TouchHints(scale, fonts)
    }
}

@Preview(name = "Survived the night", widthDp = 640, heightDp = 368, showBackground = true)
@Composable
private fun OverlayPreview() {
    val fonts = rememberGameFonts()
    Stage { scale ->
        Overlay("You survived the night!", "Tap or press Enter to continue...", scale, fonts)
    }
}