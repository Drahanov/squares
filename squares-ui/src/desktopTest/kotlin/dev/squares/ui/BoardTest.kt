package dev.squares.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.unit.Density
import dev.squares.model.Color
import dev.squares.model.Move
import dev.squares.model.PieceType
import dev.squares.model.Promotion
import dev.squares.model.Square
import dev.squares.rules.Game
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val Side = 800

private fun sq(name: String) = Square.parse(name)

/** A board in an off-screen scene, driven by real pointer events. */
private class TestBoard(
    fen: String? = null,
    val perspective: Color = Color.White,
    viewOnly: Boolean = false,
    width: Int = Side,
    height: Int = Side,
    boardSide: Int = minOf(width, height), // how big the board is expected to end up
    modifier: Modifier = Modifier,
    scrolling: Boolean = false, // inside a page that scrolls, so the height has no limit
) {
    private val cell = boardSide / 8f
    val played = mutableListOf<Move>()
    private val game = mutableStateOf(fen?.let { Game.fromFen(it) } ?: Game.start())
    private var now = 0L
    private val scene = ImageComposeScene(width, height, Density(1f)) {
        val board = @Composable {
            Board(
                modifier = modifier,
                position = game.value.position,
                legalMoves = if (viewOnly) emptyList() else game.value.legalMoves,
                perspective = perspective,
                theme = BoardTheme(animations = BoardAnimations.None),
                onMove = { played += it },
            )
        }
        if (scrolling) Column(Modifier.verticalScroll(rememberScrollState())) { board() } else board()
    }

    init {
        frame()
    }

    private fun frame() {
        now += 16
        scene.render(now * 1_000_000)
    }

    private fun at(name: String): Offset {
        val square = sq(name)
        val column = if (perspective == Color.White) square.file else 7 - square.file
        val row = if (perspective == Color.White) 7 - square.rank else square.rank
        return Offset((column + 0.5f) * cell, (row + 0.5f) * cell)
    }

    private fun send(type: PointerEventType, position: Offset) {
        scene.sendPointerEvent(type, position, timeMillis = now)
        frame()
    }

    fun tap(name: String) {
        send(PointerEventType.Press, at(name))
        send(PointerEventType.Release, at(name))
        now += 500 // so the next tap is not a double tap
    }

    fun drag(from: String, to: String) {
        val start = at(from)
        val end = at(to)
        send(PointerEventType.Press, start)
        for (step in 1..10) send(PointerEventType.Move, start + (end - start) * (step / 10f))
        send(PointerEventType.Release, end)
    }
}

class BoardTest {
    @Test
    fun tappingAPieceThenATargetPlaysTheMove() {
        val board = TestBoard()
        board.tap("e2")
        board.tap("e4")
        assertEquals(listOf(Move(sq("e2"), sq("e4"))), board.played)
    }

    @Test
    fun tappingASquareThePieceCannotReachPlaysNothing() {
        val board = TestBoard()
        board.tap("e2")
        board.tap("e5")
        assertTrue(board.played.isEmpty())
    }

    @Test
    fun onAWideScreenTheBoardFitsTheHeight() {
        val board = TestBoard(width = 2 * Side, height = Side / 2)
        board.tap("e2") // near the bottom, which is off screen if the board takes the full width
        board.tap("e4")
        assertEquals(listOf(Move(sq("e2"), sq("e4"))), board.played)
    }

    @Test
    fun onATallScreenTheBoardFitsTheWidth() = playsE4(TestBoard(width = Side / 2, height = 2 * Side))

    @Test
    fun inAScrollingPageTheBoardTakesTheWidth() = playsE4(TestBoard(height = 2 * Side, boardSide = Side, scrolling = true))

    @Test
    fun aSizeGivenByTheCallerIsKept() =
        playsE4(TestBoard(boardSide = Side / 2, modifier = Modifier.width((Side / 2).dp)))

    private fun playsE4(board: TestBoard) {
        board.tap("e2")
        board.tap("e4")
        assertEquals(listOf(Move(sq("e2"), sq("e4"))), board.played)
    }

    @Test
    fun draggingPlaysTheMove() {
        val board = TestBoard()
        board.drag("g1", "f3")
        assertEquals(listOf(Move(sq("g1"), sq("f3"))), board.played)
    }

    @Test
    fun aBoardWithoutLegalMovesIsViewOnly() {
        val board = TestBoard(viewOnly = true)
        board.tap("e2")
        board.tap("e4")
        board.drag("g1", "f3")
        assertTrue(board.played.isEmpty())
    }

    @Test
    fun squaresFollowTheBoardWhenItIsTurned() {
        val board = TestBoard(perspective = Color.Black)
        board.tap("e2")
        board.tap("e4")
        assertEquals(listOf(Move(sq("e2"), sq("e4"))), board.played)
    }

    @Test
    fun aPawnReachingTheEndAsksWhatToBecome() {
        val board = TestBoard("8/1P4k1/8/8/8/8/6K1/8 w - - 0 1")
        board.tap("b7")
        board.tap("b8")
        assertTrue(board.played.isEmpty(), "nothing is played until a piece is chosen")
        board.tap("b7") // the choices run downwards from b8; the second one is the knight
        assertEquals(listOf(Move(sq("b7"), sq("b8"), Promotion.Promote(PieceType.Knight))), board.played)
    }
}
