# Rules and model

[← Back to the main page](../README.md)

- [Model](#model)
- [Playing a game](#playing-a-game)
- [Your own rules](#your-own-rules)

Both modules are plain Kotlin and work without Compose, for example on a server.

## Model

```kotlin
val square = Square.parse("e4")
val move = Move.parse("e2e4") // UCI, e7e8q promotes to a queen
val position = Fen.parse("4k3/8/8/8/8/8/4P3/4K3")
val piece = position[Square.parse("e2")]
val fen = Fen.format(position)
```

`Position.after(move)` only moves that one piece. It does not move the rook when castling or remove a pawn
taken en passant. Use `Game` for real chess.

## Playing a game

```kotlin
var game = Game.start() // or Game.fromFen("...")
game.legalMoves
game = game.play(game.legalMoves.first())
game.status
game.fen
```

A `Game` never changes; `play` returns the next one, so undo is keeping the earlier ones.
An illegal move throws `IllegalArgumentException`.

Standard rules cover pins, check, castling, en passant, promotion, checkmate, stalemate, insufficient material
and the fifty-move rule. Threefold repetition is not detected.

## Your own rules

Implement `Rules` and pass it to `Game`:

```kotlin
object NoCastling : Rules {
    override fun legalMoves(state: GameState) = StandardRules.legalMoves(state).filterNot { move ->
        state.position[move.from]?.type == PieceType.King && kotlin.math.abs(move.from.file - move.to.file) == 2
    }

    override fun play(state: GameState, move: Move): GameState {
        require(move in legalMoves(state)) { "Illegal move: $move" }
        return StandardRules.play(state, move)
    }

    override fun status(state: GameState) = StandardRules.status(state)
}

val game = Game.start(NoCastling)
```
