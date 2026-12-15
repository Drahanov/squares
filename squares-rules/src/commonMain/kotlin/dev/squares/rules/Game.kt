package dev.squares.rules

import dev.squares.model.Color
import dev.squares.model.Move
import dev.squares.model.Position

/**
 * A game: a [state] played under [rules]. Immutable, [play] returns the next game.
 * ```
 * var game = Game.start()
 * game.legalMoves
 * game = game.play(move)
 * ```
 */
public class Game(
    public val state: GameState = GameState.start(),
    public val rules: Rules = StandardRules,
) {
    public val position: Position get() = state.position
    public val turn: Color get() = state.turn
    public val fen: String get() = state.fen
    public val legalMoves: List<Move> by lazy { rules.legalMoves(state) }
    public val status: GameStatus by lazy { rules.status(state) }

    public fun play(move: Move): Game = Game(rules.play(state, move), rules)

    public companion object {
        public fun start(rules: Rules = StandardRules): Game = Game(GameState.start(), rules)
        public fun fromFen(fen: String, rules: Rules = StandardRules): Game = Game(GameState.fromFen(fen), rules)
    }
}
