package dev.squares.model

/** What happens to a pawn that reaches the last rank: nothing, or it becomes [Promote.pieceType]. */
public sealed interface Promotion {
    public data object None : Promotion

    public data class Promote(val pieceType: PieceType) : Promotion {
        init {
            require(pieceType in allowed) { "Cannot promote to $pieceType" }
        }
    }

    public companion object {
        private val allowed = setOf(PieceType.Knight, PieceType.Bishop, PieceType.Rook, PieceType.Queen)
    }
}
