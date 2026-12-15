import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import dev.squares.fen.Fen
import dev.squares.model.BoardState
import dev.squares.model.Move
import dev.squares.model.Square
import dev.squares.ui.Board

fun main() = application {
    // Static demo of every visual state until input handling exists.
    val state = BoardState(Fen.startPosition())
        .play(Move.parse("e2e4"))
        .play(Move.parse("e7e5"))
        .select(Square.parse("g1"), setOf(Square.parse("f3"), Square.parse("h3")))
    W   indow(onCloseRequest = ::exitApplication, title = "squares") {
        Board(state)
    }
}
