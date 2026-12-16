# Animations and effects

[← Back to the main page](../README.md)

- [Animations](#animations)
- [Move effects](#move-effects)

## Animations

Moves, captures, dragging, highlights, arrows, badges, check and promotion are all animated.
Set any duration in milliseconds, or 0 to turn it off.

```kotlin
BoardTheme(animations = BoardAnimations(move = 300, check = 0))
BoardTheme(animations = BoardAnimations.None)
```

| Setting | What moves | Default |
|---|---|---|
| `move` | A piece sliding to its square | 180 |
| `capture` | The taken piece disappearing | 100 |
| `snapBack` | A piece returning after a wrong drop | 180 |
| `lift` | A dragged piece growing and settling | 120 |
| `highlight` | Selection and markers fading in | 140 |
| `arrow` | An arrow growing | 280 |
| `badge` | A badge popping in, its label sliding out | 320 |
| `check` | The checked king shaking | 700 |
| `promotion` | The choices unfolding | 200 |

`liftScale` sets how much bigger a dragged piece gets.

## Move effects

An effect is a short scene for one move. Most moves need none; save them for the big ones.

| Effect | What happens |
|---|---|
| `SpotlightEffect` | The board darkens, the piece spins once and drops heavily |
| `WaveEffect` | Squares of the landing colour light up in a wave |
| `DominoEffect` | The other pieces hop one after another |
| `PushEffect` | The neighbours are shoved away and spring back |
| `FloatEffect` | The pieces float up, then crash down |
| `ZoomEffect` | The camera pushes in on the move |
| `PartEffect` | Pieces lean out of the way of the moving one |
| `SeesawEffect` | The board tips under the landing piece |

Pass the effect together with the position **after** the move:

```kotlin
var game by remember { mutableStateOf(Game.start()) }
var effect by remember { mutableStateOf<MoveEffect?>(null) }

Board(
    position = game.position,
    legalMoves = game.legalMoves,
    effect = effect,
    onMove = { move ->
        game = game.play(move)
        effect = DominoEffect(move)
    },
)
```

- Create the effect where the move happens and keep it in state. Every new object plays once.
- `effect.millis` is how long it lasts and `effect.impactMillis` when the piece lands. Add a label then.
- `effect.frozenAtMillis` holds the scene at one moment, which is how to render it frame by frame for a video.

Writing your own effects is not open yet.
