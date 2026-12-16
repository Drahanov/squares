import androidx.compose.ui.graphics.Color
import dev.squares.model.Move
import dev.squares.model.Square
import dev.squares.rules.Game
import dev.squares.ui.Badge
import dev.squares.ui.BadgeIcon
import dev.squares.ui.BoardAnnotation
import dev.squares.ui.MoveEffect
import dev.squares.ui.SpotlightEffect
import dev.squares.ui.SeesawEffect
import dev.squares.ui.PartEffect
import dev.squares.ui.ZoomEffect
import dev.squares.ui.FloatEffect
import dev.squares.ui.PushEffect
import dev.squares.ui.DominoEffect
import dev.squares.ui.WaveEffect
import dev.squares.ui.BoardAnnotation.Arrow
import dev.squares.ui.BoardAnnotation.Highlight
import dev.squares.ui.BoardAnnotation.Mark

/**
 * A position to try things on. [script] is played move by move when the showcase opens (and on Replay);
 * in every showcase you can also move the pieces yourself. [hint] says what to look at.
 */
class Showcase(
    val name: String,
    val fen: String,
    val hint: String,
    val script: List<Move> = emptyList(),
    val lastMove: Move? = null,
    val annotations: List<BoardAnnotation> = emptyList(),
    /** Played when [MoveEffect.move] happens; [after] appears as the piece lands. */
    val effect: (() -> MoveEffect)? = null,
    val after: List<BoardAnnotation> = emptyList(),
)

private fun sq(name: String) = Square.parse(name)
private fun move(from: String, to: String) = Move(sq(from), sq(to))

private val Bolt = Badge("", Color(0xFF241C35), icon = BadgeIcon.Bolt)

val showcases = listOf(
    Showcase(
        "Spotlight",
        fen = "r1bq1rk1/pppn1ppp/4p3/3nP3/3P4/3Q1N2/PP3PPP/R1B2RK1 w - - 0 1",
        hint = "Effect: slow motion, a flip, a heavy landing and rings of light",
        script = listOf(move("d3", "h7")),
        effect = { SpotlightEffect(move("d3", "h7")) },
        after = listOf(Mark(sq("h7"), Badge("", Color(0xFFF2C53D), icon = BadgeIcon.Crown, label = "Queen sacrifice!"))),
    ),
    Showcase(
        "Wave",
        fen = "r1bqkbnr/pppp1ppp/2n5/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 2 3",
        hint = "Effect: the knight lands and the light squares ripple",
        script = listOf(move("g1", "f3")),
        effect = { WaveEffect(move("g1", "f3")) },
        after = listOf(Mark(sq("f3"), Badge.VeryGood.copy(label = "Brilliant"))),
    ),
    Showcase(
        "Domino",
        fen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/2N2N2/PPPP1PPP/R1BQK2R w KQkq - 6 5",
        hint = "Effect: the pieces hop one after another",
        script = listOf(move("c3", "d5")),
        effect = { DominoEffect(move("c3", "d5")) },
    ),
    Showcase(
        "Push",
        fen = "r1bqkb1r/pppp1ppp/2n2n2/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
        hint = "Effect: the neighbours are shoved away",
        script = listOf(move("f3", "g5")),
        effect = { PushEffect(move("f3", "g5")) },
    ),
    Showcase(
        "Float",
        fen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/2N2N2/PPPP1PPP/R1BQK2R w KQkq - 6 5",
        hint = "Effect: the pieces float up, then crash down",
        script = listOf(move("c3", "d5")),
        effect = { FloatEffect(move("c3", "d5")) },
    ),
    Showcase(
        "Zoom",
        fen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/2N2N2/PPPP1PPP/R1BQK2R w KQkq - 6 5",
        hint = "Effect: the camera pushes in on the move",
        script = listOf(move("c3", "d5")),
        effect = { ZoomEffect(move("c3", "d5")) },
    ),
    Showcase(
        "Part",
        fen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/4P3/3B1N2/PPPP1PPP/RNBQK2R w KQkq - 0 1",
        hint = "Effect: pieces lean out of the way",
        script = listOf(move("d3", "a6")),
        effect = { PartEffect(move("d3", "a6")) },
    ),
    Showcase(
        "Seesaw",
        fen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/2N2N2/PPPP1PPP/R1BQK2R w KQkq - 6 5",
        hint = "Effect: the board tips under the landing",
        script = listOf(move("c3", "d5")),
        effect = { SeesawEffect(move("c3", "d5")) },
    ),
    Showcase(
        "Moves",
        fen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
        hint = "Slides and castling. Select a piece to see the targets fade in",
        script = listOf(move("e1", "g1"), move("e8", "g8"), move("b1", "c3"), move("d7", "d6")),
    ),
    Showcase(
        "Captures",
        fen = "r1bqkbnr/ppp2ppp/2n5/3pp3/4P3/3P1N2/PPP2PPP/RNBQKB1R w KQkq - 0 4",
        hint = "Taken pieces shrink and fade",
        script = listOf(move("e4", "d5"), move("d8", "d5"), move("f3", "e5"), move("c6", "e5")),
    ),
    Showcase(
        "Drag",
        fen = "r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3",
        hint = "Drag a piece: it lifts and settles. Drop it on a wrong square and it slides back",
    ),
    Showcase(
        "Check",
        fen = "r1bqkbnr/pppp1ppp/2n5/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR b KQkq - 3 3",
        hint = "Black blunders, White mates: the king shakes and its square pulses",
        script = listOf(move("g8", "f6"), move("h5", "f7")),
    ),
    Showcase(
        "Promotion",
        fen = "8/1P4k1/8/8/8/8/6K1/8 w - - 0 1",
        hint = "Move the b7 pawn to b8 to unfold the choices",
    ),
    // Plans for White: straight arrows, a knight arrow, a castling hint.
    Showcase(
        "Arrows",
        hint = "Arrows grow from their piece, then the badge pops in",
        fen = "r1bqkbnr/pppp1ppp/2n5/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R b KQkq - 3 3",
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
        hint = "Badges pop in and labels slide out",
        fen = "r1bqkb1r/pppp1Qpp/2n2n2/4p3/2B1P3/8/PPPP1PPP/RNB1K1NR b KQkq - 0 4",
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
        hint = "Highlights fade in",
        fen = "r1bqkb1r/pppp1ppp/2n2n2/4p3/4P3/2N2N2/PPPP1PPP/R1BQKB1R w KQkq - 4 4",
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
        hint = "Highlight, arrows and a labelled badge together",
        fen = "r1bqkb1r/ppp2ppp/2n2n2/3pp1N1/2B1P3/8/PPPP1PPP/RNBQK2R w KQkq - 0 5",
        annotations = listOf(
            Highlight(sq("f7")),
            Arrow(sq("g5"), sq("f7"), badge = Bolt),
            Arrow(sq("c4"), sq("d5")),
            Mark(sq("g5"), Badge("", Color(0xFFF2C53D), icon = BadgeIcon.Crown, label = "Knight sacrifice!")),
        ),
    ),
)
