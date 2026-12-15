package dev.squares.rules

import dev.squares.model.Move

/** A rule set. [StandardRules] is the default; implement this to make your own. */
public interface Rules {
    public fun legalMoves(state: GameState): List<Move>

    /** The state after [move]. Throws [IllegalArgumentException] if [move] is not legal. */
    public fun play(state: GameState, move: Move): GameState

    public fun status(state: GameState): GameStatus
}
