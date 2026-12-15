package dev.squares.model

/** Immutable piece placement. No rules, turn or castling: this library draws boards. */
public class Position(pieces: Map<Square, Piece>) {
    public val pieces: Map<Square, Piece> = pieces.toMap()

    public operator fun get(square: Square): Piece? = pieces[square]

    /**
     * The position after [move]: the piece goes to the target (a piece there is captured), and a
     * promotion swaps its type. Only the two squares change, so castling rook moves and en passant
     * captures are not handled here: apply those as extra moves/removals from outside.
     */
    public fun after(move: Move): Position {
        val piece = requireNotNull(pieces[move.from]) { "No piece on ${move.from}" }
        val next = pieces.toMutableMap()
        next.remove(move.from)
        next[move.to] = when (val promotion = move.promotion) {
            Promotion.None -> piece
            is Promotion.Promote -> piece.copy(type = promotion.pieceType)
        }
        return Position(next)
    }

    public companion object {
        public fun empty(): Position = Position(emptyMap())
    }
}
