package dev.squares.model

/**
 * Everything the board needs to draw itself. Immutable: the owner creates a new state for every change
 * and the board only reports what the user did (state hoisting).
 *
 * @property perspective whose side is at the bottom.
 * @property selection the picked square and its legal targets, if any.
 */
public data class BoardState(
    val position: Position,
    val perspective: Color = Color.White,
    val lastMove: Move? = null,
    val selection: Selection? = null,
) {
    public fun flipped(): BoardState =
        copy(perspective = if (perspective == Color.White) Color.Black else Color.White)

    public fun select(square: Square, legalTargets: Set<Square>): BoardState =
        copy(selection = Selection(square, legalTargets))

    public fun clearSelection(): BoardState = copy(selection = null)

    /** Plays [move]: new position, remembers it as the last move, drops the selection. */
    public fun play(move: Move): BoardState =
        copy(position = position.after(move), lastMove = move, selection = null)
}
