import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import dev.squares.rules.Game
import dev.squares.ui.Board
import dev.squares.ui.BoardTheme

fun main() = application {
    var game by remember { mutableStateOf(Game.start()) }
    var lastMove by remember { mutableStateOf<Move?>(null) }
    var perspective by remember { mutableStateOf(Color.White) }
    val theme = BoardTheme()
    var showcase by remember { mutableStateOf<Showcase?>(null) }

    Window(onCloseRequest = ::exitApplication, title = "squares") {
        Column(Modifier.background(theme.background)) {
            Row(Modifier.padding(8.dp)) {
                Button(onClick = { perspective = if (perspective == Color.White) Color.Black else Color.White }) { Text("Flip") }
                Button(onClick = { showcase = null }, modifier = Modifier.padding(start = 6.dp)) { Text("Play") }
                for (s in showcases) {
                    Button(onClick = { showcase = s }, modifier = Modifier.padding(start = 6.dp)) { Text(s.name) }
                }
            }
            Text(game.status.toString(), Modifier.padding(start = 12.dp, bottom = 8.dp), color = UiColor.Gray)
            Board(
                position = showcase?.position ?: game.position,
                legalMoves = if (showcase == null) game.legalMoves else emptyList(),
                lastMove = if (showcase == null) lastMove else showcase?.lastMove,
                annotations = showcase?.annotations ?: emptyList(),
                perspective = perspective,
                theme = theme,
                onMove = { move ->
                    game = game.play(move)
                    lastMove = move
                },
            )
        }
    }
}
