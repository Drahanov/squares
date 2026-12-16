<h1 align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/logo-dark.svg">
    <img src="docs/logo-light.svg" width="420" alt="Squares">
  </picture>
</h1>

<p align="center">A Kotlin Multiplatform chess board for Compose Multiplatform, good to look at and easy to drop in.<br>
Android · iOS · Desktop</p>

<p align="center">
  <a href="https://central.sonatype.com/artifact/io.github.drahanov/squares-ui"><img src="https://img.shields.io/maven-central/v/io.github.drahanov/squares-ui" alt="Version on Maven Central"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-Apache%202.0-blue" alt="License: Apache 2.0"></a>
  <img src="https://img.shields.io/badge/platform-Android%20%7C%20iOS%20%7C%20Desktop-4a5a8a" alt="Platforms: Android, iOS, desktop">
  <img src="https://img.shields.io/badge/Kotlin%20Multiplatform-2.3.0-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin Multiplatform 2.3.0">
  <img src="https://img.shields.io/badge/Compose%20Multiplatform-1.9.3-4285F4?logo=jetpackcompose&logoColor=white" alt="Compose Multiplatform 1.9.3">
</p>

<p align="center"><img src="docs/boards.gif" width="720" alt="Four boards taking turns: plain moves, move effects, annotations and a combined finale"></p>

## What it is

Squares is a chess board library for Kotlin Multiplatform (KMP) and Compose Multiplatform (CMP) apps.
It draws a chess board and lets people play on it. You give it a position and the moves that are allowed,
and it tells you which one was played. It can also explain a game: arrows, badges, labels and short
animated scenes for the big moments.

The board knows no chess rules. Those live in a separate module that you can use, replace or leave out.

## Contents

- [Features](#features)
- [Quick start](#quick-start)
- [Documentation](#documentation)
- [Modules](#modules)
- [Run the samples](#run-the-samples)
- [Status](#status)
- [License](#license)

## Features

- **Play** by tapping or dragging, with legal move markers, promotion on the board and check
- **Looks**: light and dark themes, three piece sets, or your own colours and drawings
- **Annotations**: arrows, highlights, badges and text labels
- **Animations**: every one can be tuned or turned off
- **Move effects**: eight ready-made scenes for reviews and videos
- **Rules**: standard chess, FEN, checkmate and draws, in plain Kotlin without any UI

## Quick start

Add it from Maven Central:

```kotlin
commonMain.dependencies {
    implementation("io.github.drahanov:squares-ui:0.1.1")
    implementation("io.github.drahanov:squares-rules:0.1.1") // chess rules, optional
}
```

Then:

```kotlin
@Composable
fun Chess() {
    var game by remember { mutableStateOf(Game.start()) }
    var lastMove by remember { mutableStateOf<Move?>(null) }

    Board(
        position = game.position,
        legalMoves = game.legalMoves,
        lastMove = lastMove,
        onMove = { move ->
            game = game.play(move)
            lastMove = move
        },
    )
}
```

That is a playable game. [Getting started](docs/getting-started.md) explains each part.

## Documentation

| Page | What is in it |
|---|---|
| [Getting started](docs/getting-started.md) | Adding it to a project, the `Board` parameters, check and game end |
| [Themes and pieces](docs/themes.md) | Colours, piece sets, move markers, your own drawings |
| [Annotations](docs/annotations.md) | Arrows, highlights, badges, labels, icons |
| [Animations and effects](docs/animations.md) | Timings and the eight move effects |
| [Rules and model](docs/rules.md) | Positions, moves, FEN, game status, custom rules |

## Modules

| Module | What it holds | Needs Compose |
|---|---|---|
| `squares-model` | Squares, pieces, moves, positions, FEN | No |
| `squares-rules` | Legal moves and game status | No |
| `squares-ui` | The `Board` | Yes |

## Run the samples

The sample app has a button for every annotation, animation and effect.

```bash
./gradlew :sample-desktop:run               # desktop
./gradlew :sample-android:installDebug      # Android phone or emulator
cd sample-ios && xcodegen                   # then open SquaresSample.xcodeproj in Xcode
```

The tests run with `./gradlew :squares-ui:desktopTest :squares-rules:desktopTest :squares-model:desktopTest`.

## Status

Early (`0.x`), so the API may still change between versions.

## License

[Apache License 2.0](LICENSE).
