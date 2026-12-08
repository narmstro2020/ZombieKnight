package com.example.zombieknight

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.zombieknight.game.Assets
import com.example.zombieknight.game.Input
import com.example.zombieknight.game.World

class GameViewModel(app: Application) : AndroidViewModel(app){
    private val sounds = AndroidSounds(app)

    val input = Input()
    val world: World
    val textures = DrawableTextures(app)

    init {
        Assets.soundLoader = sounds
        world = World(input)
    }

    override fun onCleared() {
        sounds.release()
    }
}