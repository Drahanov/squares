package dev.squares.ui

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import dev.squares.model.Move
import dev.squares.model.Square
import dev.squares.rules.Game
import kotlin.test.Test

class EffectTest {
    /** Draws every effect from start to end, on a capture so the taken piece is covered too. */
    @Test
    fun everyEffectDrawsAtEveryMoment() {
        val before = Game.fromFen("4k3/8/8/3p4/8/2N5/8/4K3 w - - 0 1")
        val move = Move(Square.parse("c3"), Square.parse("d5"))
        val after = before.play(move).position
        val effects = listOf(
            SpotlightEffect(move), WaveEffect(move), DominoEffect(move), PushEffect(move),
            FloatEffect(move), ZoomEffect(move), PartEffect(move), SeesawEffect(move),
        )
        for (effect in effects) {
            val scene = ImageComposeScene(320, 320, Density(1f)) { Board(position = after, effect = effect) }
            for (millis in 0..effect.millis step 50) {
                effect.frozenAtMillis = millis
                scene.render(millis * 1_000_000L).close()
            }
            scene.close()
        }
    }
}
