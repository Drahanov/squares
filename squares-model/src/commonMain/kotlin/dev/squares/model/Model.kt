package dev.squares.model

public enum class Color { White, Black }

public enum class PieceType(public val fenChar: Char) {
    Pawn('p'), Knight('n'), Bishop('b'), Rook('r'), Queen('q'), King('k')
}

public data class Piece(val type: PieceType, val color: Color)

/** A board square. [file] 0..7 = a..h, [rank] 0..7 = 1..8. */
public data class Square(val file: Int, val rank: Int) {
    init { require(file in 0..7 && rank in 0..7) { "Square out of range: $file,$rank" } }
    override fun toString(): String = "${'a' + file}${rank + 1}"

    public companion object {
        public fun parse(name: String): Square {
            require(name.length == 2) { "Bad square: $name" }
            return Square(name[0] - 'a', name[1] - '1')
        }
    }
}

/** Immutable piece placement only. No rules, no turn, no castling: this library draws boards. */
public class Position private constructor(private val cells: Map<Square, Piece>) {
    public operator fun get(square: Square): Piece? = cells[square]
    public val pieces: Map<Square, Piece> get() = cells

    public companion object {
        public const val START_FEN: String = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

        public fun start(): Position = fromFen(START_FEN)

        /** Reads the piece-placement field of a FEN; the rest is ignored. */
        public fun fromFen(fen: String): Position {
            val rows = fen.trim().substringBefore(' ').split('/')
            require(rows.size == 8) { "FEN needs 8 ranks" }
            val map = HashMap<Square, Piece>()
            rows.forEachIndexed { i, row ->
                var file = 0
                for (ch in row) {
                    if (ch.isDigit()) { file += ch - '0'; continue }
                    val type = PieceType.entries.firstOrNull { it.fenChar == ch.lowercaseChar() }
                        ?: throw IllegalArgumentException("Bad FEN char: $ch")
                    map[Square(file, 7 - i)] = Piece(type, if (ch.isUpperCase()) Color.White else Color.Black)
                    file++
                }
                require(file == 8) { "FEN rank must have 8 files: $row" }
            }
            return Position(map)
        }
    }
}
