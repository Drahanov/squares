package dev.squares.model

import dev.squares.fen.Fen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class MoveTest {
    @Test fun parseAndPrint() {
        assertEquals("e2e4", Move.parse("e2e4").toString())
        assertEquals(Promotion.Promote(PieceType.Queen), Move.parse("e7e8q").promotion)
        assertEquals(Promotion.None, Move.parse("e7e8").promotion)
        assertEquals("e7e8q", Move.parse("e7e8q").toString())
    }

    @Test fun rejectsBadMoves() {
        assertFailsWith<IllegalArgumentException> { Move.parse("e2e2") }
        assertFailsWith<IllegalArgumentException> { Move.parse("e2") }
        assertFailsWith<IllegalArgumentException> { Move.parse("e7e8k") }
    }

    @Test fun rejectsPromotionToKing() {
        assertFailsWith<IllegalArgumentException> { Promotion.Promote(PieceType.King) }
    }

    @Test fun afterMovesPiece() {
        val next = Fen.startPosition().after(Move.parse("e2e4"))
        assertNull(next[Square.parse("e2")])
        assertEquals(Piece(PieceType.Pawn, Color.White), next[Square.parse("e4")])
        assertEquals(32, next.pieces.size)
    }

    @Test fun afterCaptures() {
        val next = Fen.parse("8/8/8/3p4/4P3/8/8/8").after(Move.parse("e4d5"))
        assertEquals(1, next.pieces.size)
        assertEquals(Color.White, next[Square.parse("d5")]?.color)
    }

    @Test fun afterPromotes() {
        val next = Fen.parse("8/4P3/8/8/8/8/8/8").after(Move.parse("e7e8q"))
        assertEquals(PieceType.Queen, next[Square.parse("e8")]?.type)
    }

    @Test fun afterFailsOnEmptySquare() {
        assertFailsWith<IllegalArgumentException> { Fen.startPosition().after(Move.parse("e4e5")) }
    }
}
