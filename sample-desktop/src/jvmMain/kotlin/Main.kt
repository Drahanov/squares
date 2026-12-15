import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import dev.squares.fen.Fen
import dev.squares.ui.Board

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "squares") {
        Board(Fen.startPosition())
    }
}
