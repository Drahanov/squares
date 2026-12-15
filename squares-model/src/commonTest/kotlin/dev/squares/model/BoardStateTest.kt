package dev.squares.model

import dev.squares.fen.Fen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BoardStateTest {
    private val start = BoardState(Fen.startPosition())

    @Test fun flippedTwiceIsSame() = assertEquals(start, start.flipped().flipped())

    @Test fun selectAndClear() {
        val e2 = Square.parse("e2")
        val selected = start.select(e2, setOf(Square.parse("e3"), Square.parse("e4")))
        assertEquals(e2, selected.selection?.square)
        assertEquals(2, selected.selection?.targets?.size)
        val cleared = selected.clearSelection()
        assertNull(cleared.selection)
    }

    @Test fun playUpdatesPositionAndLastMove() {
        val move = Move.parse("e2e4")
        val next = start.select(move.from, setOf(move.to)).play(move)
        assertEquals(move, next.lastMove)
        assertNull(next.selection)
        assertNull(next.position[move.from])
    }
}
