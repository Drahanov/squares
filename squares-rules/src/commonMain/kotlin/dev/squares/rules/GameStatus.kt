package dev.squares.rules

import dev.squares.model.Color

public enum class DrawReason { Stalemate, InsufficientMaterial, FiftyMoveRule }

public sealed interface GameStatus {
    public data class Ongoing(val inCheck: Boolean) : GameStatus
    public data class Checkmate(val winner: Color) : GameStatus
    public data class Draw(val reason: DrawReason) : GameStatus
}
