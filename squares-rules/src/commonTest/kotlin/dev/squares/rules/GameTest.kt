package dev.squares.rules

import dev.squares.model.Color
import dev.squares.model.Move
import dev.squares.model.Square
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GameTest {
    @Test fun startHas20Moves() = assertEquals(20, Game.start().legalMoves.size)

    @Test fun playReturnsNewGame() {
        val g = Game.start()
        val next = g.play(Move.parse("e2e4"))
        assertEquals(20, g.legalMoves.size)
        assertEquals(Color.Black, next.turn)
    }

    /** Custom rules: every piece may go anywhere (the old sample behaviour). */
    private object AnythingGoes : Rules {
        override fun legalMoves(state: GameState): List<Move> = buildList {
            for ((from, piece) in state.position.pieces) {
                if (piece.color != state.turn) continue
                for (f in 0..7) for (r in 0..7) {
                    val to = Square(f, r)
                    if (to != from && state.position[to]?.color != state.turn) add(Move(from, to))
                }
            }
        }
        override fun play(state: GameState, move: Move): GameState {
            require(move in legalMoves(state))
            return state.copy(position = state.position.after(move), turn = if (state.turn == Color.White) Color.Black else Color.White)
        }
        override fun status(state: GameState): GameStatus = GameStatus.Ongoing(inCheck = false)
    }

    @Test fun customRulesPlugIn() {
        val game = Game.start(AnythingGoes)
        assertTrue(Move.parse("a2a7") in game.legalMoves)
        assertEquals(Color.Black, game.play(Move.parse("a2a7")).turn)
    }
}
