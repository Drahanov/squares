# Annotations

[← Back to the main page](../README.md)

- [The three kinds](#the-three-kinds)
- [Badges and labels](#badges-and-labels)
- [Changing the look](#changing-the-look)

## The three kinds

Annotations are plain data. Pass a list to the board; new ones animate in.

```kotlin
Board(
    position = position,
    annotations = listOf(
        BoardAnnotation.Highlight(Square.parse("d5")),
        BoardAnnotation.Arrow(Square.parse("c4"), Square.parse("f7")),
        BoardAnnotation.Mark(Square.parse("f7"), Badge.VeryGood),
    ),
)
```

| Kind | What it draws |
|---|---|
| `Highlight` | A tinted square |
| `Arrow` | An arrow, L-shaped for knight moves, with an optional badge on it |
| `Mark` | A badge in the corner of a square |

Highlights and arrows take their own `color`; without one they use the theme's.

## Badges and labels

| Built-in | Sign |
|---|---|
| `Badge.Good` | ! |
| `Badge.VeryGood` | !! |
| `Badge.Interesting` | !? |
| `Badge.Dubious` | ?! |
| `Badge.Poor` | ? |
| `Badge.VeryPoor` | ?? |
| `Badge.Checkmate` | # with a "Checkmate" label |

Add a text label to any badge, or make your own with an icon:

```kotlin
Badge.VeryGood.copy(label = "Brilliant")

Badge(symbol = "", color = Color(0xFFF2C53D), icon = BadgeIcon.Crown, label = "Sacrifice!")
```

Built-in icons: `Bolt`, `Crown`, `Star`, `ThumbsDown`. `BadgeIcon.pathIcon(data)` makes one from SVG path data
drawn in a 100 × 100 box.

A label opens to the left of its badge, or to the right when there is no room. Very long labels are cut off
at the edge of the board.

## Changing the look

```kotlin
val theme = BoardTheme(
    annotations = AnnotationStyle(
        arrow = Color(0xD9C4621C),
        arrowWidth = 0.14f, // fraction of a square
        badgeStyle = BadgeStyle.Chip, // small round chip, shows no label
    ),
)
```

`ArrowStyle` and `BadgeStyle` are interfaces, so you can draw arrows and badges yourself.
