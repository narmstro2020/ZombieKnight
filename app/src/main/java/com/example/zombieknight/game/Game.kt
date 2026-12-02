package com.example.zombieknight.game

import kotlin.math.min
import kotlin.math.round

data class HudState(
    val score: Int,
    val health: Int,
    val night: Int,
    val sunrise: Int,
    val paused: Boolean,
    val mainText: String,
    val subText: String
)

class Game(private val world: World, private val player: Player) {

    var score = 0

    var roundNumber = 1

    var frameCount = 0

    var roundTime = STARTING_ROUND_TIME

    var zombieCreationTime = STARTING_ZOMBIE_CREATION_TIME

    var paused = false
        private set

    var mainText = ""
        private set

    var subText = ""
        private set

    private var onResume: (() -> Unit)? = null

    private val lostRubySound = Assets.sound("lost_ruby")

    private val rubyPickupSound = Assets.sound("ruby_pickup")

    val music = Assets.sound("level_music", loop = true)

    fun update() {
        var secondPassed = false
        frameCount += 1
        if (frameCount % 60 == 0) {
            roundTime -= 1
            frameCount = 0
            secondPassed = true
        }
        checkCollisions()
        if (secondPassed) addZombie()
        checkRoundCompletion()
        checkGameOver()
    }

    fun hud() = HudState(score, player.health, roundNumber, roundTime, paused, mainText, subText)

    private fun addZombie() {
        if (roundTime % zombieCreationTime == 0) world.spawnZombie(roundNumber, 5 + roundNumber)
    }

    private fun checkCollisions() {
        for (b in world.bullets) {
            for (z in world.zombies) {
                if (b.alive && b.rect.intersects(z.rect)) {
                    b.alive = false
                    z.die()
                }
            }
        }

        for (z in world.zombies) {
            if (z.alive && player.rect.intersects(z.rect)) {
                if (z.isDead) {
                    z.kickSound.play()
                    z.alive = false
                    score += 25
                    world.spawnRuby()
                } else {
                    player.health -= 20
                    player.hitSound.play()
                    player.pos.x -= 256 * z.direction
                    player.setBottomLeft(player.pos)
                }
            }
        }

        for (r in world.rubies) {
            if (r.alive && player.rect.intersects(r.rect)) {
                r.alive = false
                rubyPickupSound.play()
                score += 100
                player.health = min(player.health + 10, Player.STARTING_HEALTH)
            }
        }

        for (z in world.zombies) {
            if (z.alive && !z.isDead) {
                for (r in world.rubies) {
                    if (r.alive && z.rect.intersects(r.rect)) {
                        r.alive = false
                        lostRubySound.play()
                        world.spawnZombie(roundNumber, 5 + roundNumber)
                    }
                }
            }
        }
    }

    private fun checkRoundCompletion() {

    }

    private fun checkGameOver() {

    }

    private fun startNewRound() {

    }

    fun pauseGame() {

    }

    fun resume() {

    }

    private fun resetGame() {

    }


    companion object {
        const val STARTING_ROUND_TIME = 30
        const val STARTING_ZOMBIE_CREATION_TIME = 5
    }

}