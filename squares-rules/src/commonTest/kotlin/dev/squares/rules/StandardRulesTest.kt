package dev.squares.rules

import dev.squares.model.Color
import dev.squares.model.Move
import dev.squares.model.PieceType
import dev.squares.model.Square
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class StandardRulesTest {
    private fun play(fen: String, vararg moves: String) =
        moves.fold(GameState.fromFen(fen)) { s, m -> StandardRules.play(s, Move.parse(m)) }

    private val start = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

    @Test fun fenRoundTrip() {
        val fen = "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1"
        assertEquals(fen, GameState.fromFen(fen).fen)
    }

    @Test fun illegalMoveRejected() {
        assertFailsWith<IllegalArgumentException> { play(start, "e2e5") }
        assertFailsWith<IllegalArgumentException> { play(start, "e7e5") } // not black's turn
    }

    @Test fun doubleStepSetsEnPassantSquare() =
        assertEquals(Square.parse("e3"), play(start, "e2e4").enPassant)

    @Test fun enPassantCapturesThePawn() {
        val s = play(start, "e2e4", "a7a6", "e4e5", "d7d5", "e5d6")
        assertEquals(null, s.position[Square.parse("d5")])
        assertEquals(PieceType.Pawn, s.position[Square.parse("d6")]?.type)
    }

    @Test fun castlingMovesRookAndDropsRights() {
        val s = play("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1", "e1g1")
        assertEquals(PieceType.Rook, s.position[Square.parse("f1")]?.type)
        assertEquals(PieceType.King, s.position[Square.parse("g1")]?.type)
        assertTrue(!s.castling.whiteKingSide && !s.castling.whiteQueenSide && s.castling.blackKingSide)
    }

    @Test fun cannotCastleThroughCheck() {
        val s = GameState.fromFen("4k3/8/8/8/8/8/5r2/R3K2R w KQ - 0 1")
        assertTrue(Move.parse("e1g1") !in StandardRules.legalMoves(s))
        assertTrue(Move.parse("e1c1") in StandardRules.legalMoves(s))
    }

    @Test fun promotionChangesPiece() {
        val s = play("8/4P3/8/8/8/8/8/k6K w - - 0 1", "e7e8n")
        assertEquals(PieceType.Knight, s.position[Square.parse("e8")]?.type)
        assertEquals(4, StandardRules.legalMoves(GameState.fromFen("8/4P3/8/8/8/8/8/k6K w - - 0 1")).count { it.from == Square.parse("e7") })
    }

    @Test fun foolsMateIsCheckmate() {
        val s = play(start, "f2f3", "e7e5", "g2g4", "d8h4")
        assertEquals(GameStatus.Checkmate(Color.Black), StandardRules.status(s))
    }

    @Test fun stalemate() =
        assertEquals(GameStatus.Draw(DrawReason.Stalemate), StandardRules.status(GameState.fromFen("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1")))

    @Test fun insufficientMaterial() =
        assertEquals(GameStatus.Draw(DrawReason.InsufficientMaterial), StandardRules.status(GameState.fromFen("8/8/4k3/8/8/3KB3/8/8 w - - 0 1")))

    @Test fun checkIsReported() =
        assertEquals(GameStatus.Ongoing(inCheck = true), StandardRules.status(GameState.fromFen("4k3/8/8/8/8/8/4R3/4K3 b - - 0 1")))

    @Test fun pinnedPieceCannotMove() {
        val s = GameState.fromFen("4k3/4r3/8/8/8/8/4B3/4K3 w - - 0 1")
        assertEquals(emptyList(), StandardRules.legalMoves(s).filter { it.from == Square.parse("e2") })
    }
}
