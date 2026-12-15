package dev.squares.fen

import dev.squares.model.Color
import dev.squares.model.Piece
import dev.squares.model.PieceType
import dev.squares.model.Square
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class FenTest {
    @Test fun startHas32Pieces() = assertEquals(32, Fen.startPosition().pieces.size)

    @Test fun e1IsWhiteKing() =
        assertEquals(Piece(PieceType.King, Color.White), Fen.startPosition()[Square.parse("e1")])

    @Test fun roundTrip() {
        val placement = "r1bqkb1r/pppp1ppp/2n2n2/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R"
        assertEquals(placement, Fen.format(Fen.parse(placement)))
    }

    @Test fun rejectsBadInput() {
        assertFailsWith<IllegalArgumentException> { Fen.parse("8/8/8") }
        assertFailsWith<IllegalArgumentException> { Fen.parse("9/8/8/8/8/8/8/8") }
        assertFailsWith<IllegalArgumentException> { Fen.parse("x7/8/8/8/8/8/8/8") }
    }
}
