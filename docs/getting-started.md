# Getting started

[← Back to the main page](../README.md)

- [Add it to your project](#add-it-to-your-project)
- [The board](#the-board)
- [Check and game end](#check-and-game-end)

## Add it to your project

Squares is not published yet. Copy the `squares-model`, `squares-rules` and `squares-ui` folders into your
project, then include them:

```kotlin
// settings.gradle.kts
include(":squares-model", ":squares-rules", ":squares-ui")
```

```kotlin
// your module's build.gradle.kts
commonMain.dependencies {
    implementation(project(":squares-ui"))
    implementation(project(":squares-rules")) // optional
}
```

Their build files use the version catalog, so your `gradle/libs.versions.toml` needs the plugins they name
(`kotlinMultiplatform`, `composeMultiplatform`, `composeCompiler`, `androidLibrary`).
Built with Kotlin 2.3.0 and Compose Multiplatform 1.9.3. Android needs API 26 or newer.

## The board

`Board` draws what you give it and reports what the player does. It never changes the position itself.

| Parameter | Meaning |
|---|---|
| `position` | The pieces to draw |
| `legalMoves` | What may be played. Empty means view only |
| `onMove` | Called with the move the player made |
| `lastMove` | Highlighted on the board |
| `annotations` | [Arrows, highlights and badges](annotations.md) |
| `perspective` | The side at the bottom |
| `theme` | [Colours, pieces and timings](themes.md) |
| `checkedKing` | The square of a king in check |
| `effect` | A [move effect](animations.md#move-effects) to play |

The board is square and fills the width it is given. Size it with `modifier`.

When a pawn reaches the last rank, the board asks which piece it becomes and then calls `onMove` with that move.

## Check and game end

The rules module tells you the status of a game:

```kotlin
when (val status = game.status) {
    is GameStatus.Ongoing -> if (status.inCheck) "Check" else "Playing"
    is GameStatus.Checkmate -> "${status.winner} wins"
    is GameStatus.Draw -> "Draw: ${status.reason}"
}
```

To make a king in check glow, tell the board where it is:

```kotlin
fun checkedKing(game: Game): Square? {
    val status = game.status
    val inCheck = status is GameStatus.Checkmate || (status is GameStatus.Ongoing && status.inCheck)
    if (!inCheck) return null
    return game.position.pieces.entries.first { it.value == Piece(PieceType.King, game.turn) }.key
}

Board(position = game.position, checkedKing = checkedKing(game))
```
