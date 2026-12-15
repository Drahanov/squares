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
    var theme by remember { mutableStateOf(themes.first().second) }

    Window(onCloseRequest = ::exitApplication, title = "squares") {
        Column(Modifier.background(theme.background)) {
            Row(Modifier.padding(8.dp)) {
                Button(onClick = { perspective = if (perspective == Color.White) Color.Black else Color.White }) { Text("Flip") }
            }
            for (rowThemes in themes.chunked(5)) {
                Row(Modifier.padding(horizontal = 8.dp)) {
                    for ((name, t) in rowThemes) {
                        Button(onClick = { theme = t }, modifier = Modifier.padding(end = 6.dp)) { Text(name) }
                    }
                }
            }
            Text(game.status.toString(), Modifier.padding(start = 12.dp, bottom = 8.dp), color = UiColor.Gray)
            Board(
                position = game.position,
                legalMoves = game.legalMoves,
                lastMove = lastMove,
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
