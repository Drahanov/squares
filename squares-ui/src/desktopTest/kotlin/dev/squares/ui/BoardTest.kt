package dev.squares.ui

import androidx.compose.runtime.mutableStateOf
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
private const val Cell = Side / 8f

private fun sq(name: String) = Square.parse(name)

/** A board in an off-screen scene, driven by real pointer events. */
private class TestBoard(fen: String? = null, val perspective: Color = Color.White, viewOnly: Boolean = false) {
    val played = mutableListOf<Move>()
    private val game = mutableStateOf(fen?.let { Game.fromFen(it) } ?: Game.start())
    private var now = 0L
    private val scene = ImageComposeScene(Side, Side, Density(1f)) {
        Board(
            position = game.value.position,
            legalMoves = if (viewOnly) emptyList() else game.value.legalMoves,
            perspective = perspective,
            theme = BoardTheme(animations = BoardAnimations.None),
            onMove = { played += it },
        )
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
        return Offset((column + 0.5f) * Cell, (row + 0.5f) * Cell)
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
