package dev.squares.ui

import dev.squares.model.Move
import dev.squares.model.Square
import dev.squares.rules.Game
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private fun sq(name: String) = Square.parse(name)

/** What the board decides to animate between two positions. */
class ChangeTest {
    private fun change(fen: String, from: String, to: String): Change {
        val before = Game.fromFen(fen)
        val move = before.legalMoves.first { it.from == sq(from) && it.to == sq(to) }
        return findChange(before.position, before.play(move).position, Move(sq(from), sq(to)))
    }

    private fun Change.slid() = slides.map { "${it.from}${it.to}" }.toSet()
    private fun Change.taken() = captured.map { "${it.square}" }

    @Test
    fun aCaptureSlidesOnePieceAndRemovesTheOther() {
        val change = change("4k3/8/8/3p4/4P3/8/8/4K3 w - - 0 1", "e4", "d5")
        assertEquals(setOf("e4d5"), change.slid())
        assertEquals(listOf("d5"), change.taken())
    }

    @Test
    fun castlingSlidesBothPieces() {
        val change = change("4k3/8/8/8/8/8/8/4K2R w K - 0 1", "e1", "g1")
        assertEquals(setOf("e1g1", "h1f1"), change.slid())
        assertTrue(change.captured.isEmpty())
    }

    @Test
    fun enPassantRemovesThePawnThatWasPassed() {
        val change = change("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1", "e5", "d6")
        assertEquals(setOf("e5d6"), change.slid())
        assertEquals(listOf("d5"), change.taken())
    }

    @Test
    fun aNewPositionIsNotAnimated() {
        val change = findChange(Game.start().position, Game.fromFen("4k3/8/8/8/8/8/8/4K3 w - - 0 1").position, null)
        assertTrue(change.slides.isEmpty() && change.captured.isEmpty())
    }
}
