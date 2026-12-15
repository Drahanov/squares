package dev.squares.fen

import dev.squares.model.Color
import dev.squares.model.Piece
import dev.squares.model.PieceType
import dev.squares.model.Position
import dev.squares.model.Square

private const val FIELD_SEPARATOR = ' '
private const val RANK_SEPARATOR = '/'
private const val RANK_COUNT = 8

/** FEN text <-> [Position]. Only the piece-placement field is used; turn, castling etc. are ignored. */
public object Fen {
    public const val START: String = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

    public fun startPosition(): Position = parse(START)

    public fun parse(fen: String): Position {
        val ranks = fen.trim().substringBefore(FIELD_SEPARATOR).split(RANK_SEPARATOR)
        require(ranks.size == RANK_COUNT) { "FEN needs 8 ranks, got ${ranks.size}" }

        val pieces = HashMap<Square, Piece>()
        // FEN lists rank 8 first, our rank index 7 is the top, so row i maps to rank 7 - i.
        ranks.forEachIndexed { row, text ->
            var file = 0
            for (ch in text) {
                if (ch.isDigit()) { file += ch - '0'; continue }
                require(file < 8) { "FEN rank has too many files: $text" }
                pieces[Square(file, 7 - row)] = pieceFor(ch)
                file++
            }
            require(file == 8) { "FEN rank must have 8 files: $text" }
        }
        return Position(pieces)
    }

    /** Piece-placement field only, e.g. `rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR`. */
    public fun format(position: Position): String =
        (7 downTo 0).joinToString(RANK_SEPARATOR.toString()) { rank ->
            buildString {
                var empty = 0
                for (file in 0..7) {
                    val piece = position[Square(file, rank)]
                    if (piece == null) { empty++; continue }
                    if (empty > 0) { append(empty); empty = 0 }
                    append(charFor(piece))
                }
                if (empty > 0) append(empty)
            }
        }

    private val letters = mapOf(
        PieceType.Pawn to 'p', PieceType.Knight to 'n', PieceType.Bishop to 'b',
        PieceType.Rook to 'r', PieceType.Queen to 'q', PieceType.King to 'k',
    )

    private fun pieceFor(ch: Char): Piece {
        val type = letters.entries.firstOrNull { it.value == ch.lowercaseChar() }?.key
            ?: throw IllegalArgumentException("Bad FEN char: $ch")
        return Piece(type, if (ch.isUpperCase()) Color.White else Color.Black)
    }

    private fun charFor(piece: Piece): Char {
        val ch = letters.getValue(piece.type)
        return if (piece.color == Color.White) ch.uppercaseChar() else ch
    }
}
