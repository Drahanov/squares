package dev.squares.rules

import dev.squares.fen.Fen
import dev.squares.model.Color
import dev.squares.model.Position
import dev.squares.model.Square

// FEN symbols, named so the code below reads as words.
private const val WHITE_TO_MOVE = "w"
private const val BLACK_TO_MOVE = "b"
private const val NOTHING = "-"
private const val WHITE_KING_SIDE = 'K'
private const val WHITE_QUEEN_SIDE = 'Q'
private const val BLACK_KING_SIDE = 'k'
private const val BLACK_QUEEN_SIDE = 'q'
private val WHITESPACE = Regex("\\s+")

public data class CastlingRights(
    val whiteKingSide: Boolean = true,
    val whiteQueenSide: Boolean = true,
    val blackKingSide: Boolean = true,
    val blackQueenSide: Boolean = true,
) {
    public fun kingSide(color: Color): Boolean = if (color == Color.White) whiteKingSide else blackKingSide
    public fun queenSide(color: Color): Boolean = if (color == Color.White) whiteQueenSide else blackQueenSide
}

/**
 * Everything a FEN string holds. [enPassant] is the square a pawn skipped over on the last move.
 * Custom [Rules] may ignore the fields they don't need.
 */
public data class GameState(
    val position: Position,
    val turn: Color = Color.White,
    val castling: CastlingRights = CastlingRights(),
    val enPassant: Square? = null,
    val halfmoveClock: Int = 0,
    val fullmoveNumber: Int = 1,
) {
    /** Full six-field FEN. */
    val fen: String
        get() {
            val c = buildString {
                if (castling.whiteKingSide) append(WHITE_KING_SIDE)
                if (castling.whiteQueenSide) append(WHITE_QUEEN_SIDE)
                if (castling.blackKingSide) append(BLACK_KING_SIDE)
                if (castling.blackQueenSide) append(BLACK_QUEEN_SIDE)
            }.ifEmpty { NOTHING }
            val side = if (turn == Color.White) WHITE_TO_MOVE else BLACK_TO_MOVE
            return "${Fen.format(position)} $side $c ${enPassant ?: NOTHING} $halfmoveClock $fullmoveNumber"
        }

    public companion object {
        public fun start(): GameState = fromFen(Fen.START)

        /** The last two FEN fields are optional. */
        public fun fromFen(fen: String): GameState {
            val fields = fen.trim().split(WHITESPACE)
            require(fields.size >= 2) { "FEN needs at least placement and turn" }
            val turn = when (fields[1]) {
                WHITE_TO_MOVE -> Color.White
                BLACK_TO_MOVE -> Color.Black
                else -> throw IllegalArgumentException("Bad turn: ${fields[1]}")
            }
            val c = fields.getOrElse(2) { NOTHING }
            return GameState(
                position = Fen.parse(fields[0]),
                turn = turn,
                castling = CastlingRights(
                    whiteKingSide = WHITE_KING_SIDE in c, whiteQueenSide = WHITE_QUEEN_SIDE in c,
                    blackKingSide = BLACK_KING_SIDE in c, blackQueenSide = BLACK_QUEEN_SIDE in c,
                ),
                enPassant = fields.getOrElse(3) { NOTHING }.let { if (it == NOTHING) null else Square.parse(it) },
                halfmoveClock = fields.getOrNull(4)?.toInt() ?: 0,
                fullmoveNumber = fields.getOrNull(5)?.toInt() ?: 1,
            )
        }
    }
}
