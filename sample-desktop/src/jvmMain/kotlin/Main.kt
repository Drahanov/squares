import androidx.compose.ui.window.rememberWindowState
import androidx.compose.runtime.key
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as UiColor
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import dev.squares.model.Color
import dev.squares.model.Move
import dev.squares.model.Piece
import dev.squares.model.PieceType
import dev.squares.model.Square
import dev.squares.rules.GameStatus
import dev.squares.ui.BoardAnimations
import dev.squares.ui.MoveEffect
import kotlinx.coroutines.delay
import dev.squares.rules.Game
import dev.squares.ui.Badge
import dev.squares.ui.Board
import dev.squares.ui.BoardAnnotation.Mark
import dev.squares.ui.BoardTheme
import dev.squares.ui.PieceStyle
import dev.squares.ui.VectorPieces

/** The king to glow: the side to move, when it is in check or mated. */
fun checkedKing(game: Game): Square? {
    val status = game.status
    val inCheck = status is GameStatus.Checkmate || (status is GameStatus.Ongoing && status.inCheck)
    if (!inCheck) return null
    return (0..63).map { Square(it % 8, it / 8) }
        .firstOrNull { game.position[it] == Piece(PieceType.King, game.turn) }
}

private fun BoardAnimations.slower(times: Int) = copy(
    move = move * times, capture = capture * times, snapBack = snapBack * times, lift = lift * times,
    highlight = highlight * times, arrow = arrow * times, badge = badge * times, check = check * times,
    promotion = promotion * times,
)

private enum class Speed(val times: Int) { Normal(1), Slow(5), Off(0) }

fun main() = application {
    var game by remember { mutableStateOf(Game.start()) }
    var lastMove by remember { mutableStateOf<Move?>(null) }
    var perspective by remember { mutableStateOf(Color.White) }
    val systemDark = isSystemInDarkTheme()
    var dark by remember { mutableStateOf(systemDark) }
    var style by remember { mutableStateOf(PieceStyle.Playful) }
    var speed by remember { mutableStateOf(Speed.Normal) }
    var showcase by remember { mutableStateOf<Showcase?>(null) }
    var run by remember { mutableStateOf(0) } // goes up to restart the board

    val base = if (dark) BoardTheme.Dark else BoardTheme()
    val animations = if (speed == Speed.Off) BoardAnimations.None else base.animations.slower(speed.times)
    val theme = base.copy(pieces = (base.pieces as VectorPieces).copy(style = style), animations = animations)

    var effect by remember { mutableStateOf<MoveEffect?>(null) }
    var landed by remember { mutableStateOf(false) }

    fun play(move: Move) {
        game = game.play(move)
        lastMove = move
        landed = false
        effect = showcase?.effect?.invoke()?.takeIf { it.move == move }
    }

    LaunchedEffect(effect) {
        effect?.let {
            delay(it.impactMillis.toLong())
            landed = true
        }
    }

    fun open(next: Showcase?) {
        effect = null
        landed = false
        showcase = next
        game = next?.let { Game.fromFen(it.fen) } ?: Game.start()
        lastMove = next?.lastMove
        run++
    }

    LaunchedEffect(run) {
        for (move in showcase?.script.orEmpty()) {
            delay(1200L * maxOf(1, speed.times / 2))
            if (move !in game.legalMoves) break // you moved a piece yourself
            play(move)
        }
    }

    Window(
        onCloseRequest = ::exitApplication,
        title = "squares",
        state = rememberWindowState(width = 720.dp, height = 900.dp),
    ) {
        Column(Modifier.background(theme.background).fillMaxSize()) {
            FlowRow(Modifier.padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { perspective = if (perspective == Color.White) Color.Black else Color.White }) { Text("Flip") }
                Button(onClick = { dark = !dark }) { Text(if (dark) "Light" else "Dark") }
                Button(onClick = { style = PieceStyle.entries[(style.ordinal + 1) % PieceStyle.entries.size] }) { Text(style.name) }
                Button(onClick = { speed = Speed.entries[(speed.ordinal + 1) % Speed.entries.size] }) { Text("Speed: ${speed.name}") }
                Button(onClick = { open(showcase) }) { Text("Replay") }
            }
            FlowRow(Modifier.padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { open(null) }) { Text("Play") }
                for (s in showcases) Button(onClick = { open(s) }) { Text(s.name) }
            }
            Text(
                showcase?.hint ?: game.status.toString(),
                Modifier.padding(start = 12.dp, top = 4.dp, bottom = 8.dp),
                color = UiColor.Gray,
            )
            key(run) {
                Board(
                    position = game.position,
                    legalMoves = game.legalMoves,
                    lastMove = lastMove,
                    // Annotations belong to the showcase's starting position.
                    annotations = (
                        if (landed) showcase?.after.orEmpty()
                        else showcase?.takeIf { game.fen == Game.fromFen(it.fen).fen }?.annotations.orEmpty()
                        ) + listOfNotNull(
                        checkedKing(game)?.takeIf { game.status is GameStatus.Checkmate }?.let { Mark(it, Badge.Checkmate) },
                    ),
                    perspective = perspective,
                    theme = theme,
                    check = checkedKing(game),
                    effect = effect,
                    onMove = ::play,
                )
            }
        }
    }
}
