import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import dev.squares.model.Position
import dev.squares.ui.Board

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "squares") {
        Board(Position.start())
    }
}
