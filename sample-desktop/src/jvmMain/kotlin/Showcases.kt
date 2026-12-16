import androidx.compose.ui.graphics.Color
import dev.squares.model.Move
import dev.squares.model.Square
import dev.squares.rules.Game
import dev.squares.ui.Badge
import dev.squares.ui.BadgeIcon
import dev.squares.ui.BoardAnnotation
import dev.squares.ui.BoardAnnotation.Arrow
import dev.squares.ui.BoardAnnotation.Highlight
import dev.squares.ui.BoardAnnotation.Mark

/** A frozen position with annotations, to show what the board can draw. */
class Showcase(val name: String, fen: String, val lastMove: Move? = null, val annotations: List<BoardAnnotation>) {
    val position = Game.fromFen(fen).position
}

private fun sq(name: String) = Square.parse(name)
private fun move(from: String, to: String) = Move(sq(from), sq(to))

private val Bolt = Badge("", Color(0xFF241C35), icon = BadgeIcon.Bolt)

val showcases = listOf(
    // Plans for White: straight arrows, a knight arrow, a castling hint.
    Showcase(
        "Arrows",
        "r1bqkbnr/pppp1ppp/2n5/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R b KQkq - 3 3",
        annotations = listOf(
            Arrow(sq("c4"), sq("f7"), badge = Bolt),
            Arrow(sq("f3"), sq("e5"), badge = Bolt),
            Arrow(sq("d2"), sq("d4")),
            Arrow(sq("e1"), sq("g1")),
        ),
    ),
    // A game review: the move quality badges.
    Showcase(
        "Badges",
        "r1bqkb1r/pppp1Qpp/2n2n2/4p3/2B1P3/8/PPPP1PPP/RNB1K1NR b KQkq - 0 4",
        lastMove = move("h5", "f7"),
        annotations = listOf(
            Mark(sq("f7"), Badge.VeryGood.copy(label = "Brilliant")),
            Mark(sq("f6"), Badge("", Color(0xFFE8735F), icon = BadgeIcon.ThumbsDown)),
            Mark(sq("c4"), Badge.Good),
            Mark(sq("c6"), Badge.Poor),
        ),
    ),
    // Squares to watch: highlights with your own colours.
    Showcase(
        "Highlights",
        "r1bqkb1r/pppp1ppp/2n2n2/4p3/4P3/2N2N2/PPPP1PPP/R1BQKB1R w KQkq - 4 4",
        annotations = listOf(
            Highlight(sq("d5")),
            Highlight(sq("e5"), Color(0x80FFB020)),
            Highlight(sq("d4"), Color(0x801BACA6)),
            Highlight(sq("f7"), Color(0x802D6BFF)),
        ),
    ),
    // Everything together: a tactic with the threat, the target and the verdict.
    Showcase(
        "Tactic",
        "r1bqkb1r/ppp2ppp/2n2n2/3pp1N1/2B1P3/8/PPPP1PPP/RNBQK2R w KQkq - 0 5",
        annotations = listOf(
            Highlight(sq("f7")),
            Arrow(sq("g5"), sq("f7"), badge = Bolt),
            Arrow(sq("c4"), sq("d5")),
            Mark(sq("g5"), Badge("", Color(0xFFF2C53D), icon = BadgeIcon.Crown, label = "Knight sacrifice!")),
        ),
    ),
)
