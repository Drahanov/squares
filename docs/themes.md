# Themes and pieces

[← Back to the main page](../README.md)

- [Themes](#themes)
- [Colours](#colours)
- [Pieces](#pieces)
- [Move markers](#move-markers)

## Themes

Two themes are built in: `BoardTheme()` (light blue) and `BoardTheme.Dark` (slate).

```kotlin
Board(position, theme = if (isSystemInDarkTheme()) BoardTheme.Dark else BoardTheme())
```

| Property | Meaning |
|---|---|
| `colors` | The board's colours |
| `pieces` | How pieces are drawn |
| `annotations` | How [annotations](annotations.md) are drawn |
| `animations` | [Timings](animations.md) |
| `targetMarker` | How possible moves are marked |
| `showCoordinates` | The a–h and 1–8 labels |
| `cornerRadius` | Rounded board corners, as a fraction of a square (0 by default) |

## Colours

Start from a built-in set and change what you need:

```kotlin
val green = BoardTheme(
    colors = BoardColors.Light.copy(
        lightSquare = Color(0xFFE4EEE6),
        darkSquare = Color(0xFF7FA58C),
        sheen = Color.Transparent, // flat squares
    ),
)
```

## Pieces

There are three built-in sets: `Playful` (default), `Cartoon` and `Classic`. Each side has its own colours.

```kotlin
val theme = BoardTheme()
val classic = theme.copy(pieces = (theme.pieces as VectorPieces).copy(style = PieceStyle.Classic))
```

To draw your own pieces, implement `PieceSet`:

```kotlin
object Discs : PieceSet {
    override fun draw(scope: DrawScope, piece: Piece, center: Offset, cell: Float) {
        val color = if (piece.color == dev.squares.model.Color.White) Color.White else Color.Black
        scope.drawCircle(color, radius = cell * 0.3f, center = center)
    }
}
```

## Move markers

`TargetMarker.Square` (default) tints the squares a piece can go to; `TargetMarker.Dot` marks them with a dot.
You can also draw your own. The colour it gets is `colors.legalMove`.

```kotlin
val ring = TargetMarker { color, origin, cell ->
    drawCircle(color, radius = cell * 0.3f, center = origin + Offset(cell / 2, cell / 2), style = Stroke(cell * 0.06f))
}
val theme = BoardTheme(targetMarker = ring)
```
