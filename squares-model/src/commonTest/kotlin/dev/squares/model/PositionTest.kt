package dev.squares.model

import kotlin.test.Test
import kotlin.test.assertEquals

class PositionTest {
    @Test fun startHas32Pieces() = assertEquals(32, Position.start().pieces.size)
    @Test fun e1IsWhiteKing() =
        assertEquals(Piece(PieceType.King, Color.White), Position.start()[Square.parse("e1")])
    @Test fun squareToString() = assertEquals("h8", Square(7, 7).toString())
}
