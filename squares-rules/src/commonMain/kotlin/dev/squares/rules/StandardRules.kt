package dev.squares.rules

import dev.squares.model.Move

/**
 * Standard chess: legal moves (pins, check, castling, en passant, promotion), checkmate, stalemate,
 * insufficient material and the fifty-move rule. Threefold repetition needs history, so it is not here.
 */
public object StandardRules : Rules {
    override fun legalMoves(state: GameState): List<Move> = dev.squares.rules.legalMoves(state)

    override fun play(state: GameState, move: Move): GameState {
        require(move in legalMoves(state)) { "Illegal move: $move" }
        return applyUnchecked(state, move)
    }

    override fun status(state: GameState): GameStatus {
        val check = inCheck(state.position, state.turn)
        return when {
            legalMoves(state).isEmpty() ->
                if (check) GameStatus.Checkmate(winner = state.turn.opposite()) else GameStatus.Draw(DrawReason.Stalemate)
            insufficientMaterial(state.position) -> GameStatus.Draw(DrawReason.InsufficientMaterial)
            state.halfmoveClock >= 100 -> GameStatus.Draw(DrawReason.FiftyMoveRule)
            else -> GameStatus.Ongoing(inCheck = check)
        }
    }
}
