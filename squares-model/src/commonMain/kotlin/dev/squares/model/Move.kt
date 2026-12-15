package dev.squares.model

/** A move from one square to another, optionally promoting a pawn. Written in UCI style, e.g. `e2e4`, `e7e8q`. */
public data class Move(val from: Square, val to: Square, val promotion: Promotion = Promotion.None) {
    init {
        require(from != to) { "Move must change squares: $from" }
    }

    override fun toString(): String = "$from$to" + when (promotion) {
        Promotion.None -> ""
        is Promotion.Promote -> uciLetters.getValue(promotion.pieceType).toString()
    }

    public companion object {
        private val uciLetters = mapOf(
            PieceType.Knight to 'n', PieceType.Bishop to 'b', PieceType.Rook to 'r', PieceType.Queen to 'q',
        )

        public fun parse(uci: String): Move {
            require(uci.length == 4 || uci.length == 5) { "Bad move: $uci" }
            val promotion = uci.getOrNull(4)?.let { ch ->
                val type = uciLetters.entries.firstOrNull { it.value == ch }?.key
                    ?: throw IllegalArgumentException("Bad promotion piece: $ch")
                Promotion.Promote(type)
            } ?: Promotion.None
            return Move(Square.parse(uci.substring(0, 2)), Square.parse(uci.substring(2, 4)), promotion)
        }
    }
}
