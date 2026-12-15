package dev.squares.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color as UiColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import dev.squares.model.Color
import dev.squares.model.Move
import dev.squares.model.Piece
import dev.squares.model.PieceType
import dev.squares.model.Position
import dev.squares.model.Promotion
import dev.squares.model.Square

private val Light = UiColor(0xFFEEEED2)
private val Dark = UiColor(0xFF769656)
private val LastMoveTint = UiColor(0x66F6F669)
private val SelectedTint = UiColor(0x8814551E)
private val TargetTint = UiColor(0x55000000)

private class Drag(val from: Square, val piece: Piece, val pointer: Offset)

/**
 * A chess board. Give it a [position] and the [legalMoves] to allow; when the user plays one
 * (tap piece, tap target, or drag), [onMove] is called. With no [legalMoves] the board is view-only.
 * The board knows no rules: update [position] yourself after [onMove].
 * A promotion becomes a queen for now.
 */
@Composable
public fun Board(
    position: Position,
    modifier: Modifier = Modifier,
    legalMoves: List<Move> = emptyList(),
    lastMove: Move? = null,
    perspective: Color = Color.White,
    onMove: (Move) -> Unit = {},
) {
    val currentPosition by rememberUpdatedState(position)
    val currentMoves by rememberUpdatedState(legalMoves)
    val currentPerspective by rememberUpdatedState(perspective)
    val currentOnMove by rememberUpdatedState(onMove)
    var selected by remember { mutableStateOf<Square?>(null) }
    var drag by remember { mutableStateOf<Drag?>(null) }

    // The side to move is whoever owns the pieces in legalMoves. Its pieces can be picked even without moves.
    fun canSelect(square: Square): Boolean {
        val mover = currentMoves.firstOrNull()?.let { currentPosition[it.from]?.color } ?: return false
        return currentPosition[square]?.color == mover
    }

    fun play(from: Square, to: Square): Boolean {
        val candidates = currentMoves.filter { it.from == from && it.to == to }
        val move = candidates.firstOrNull { it.promotion == Promotion.Promote(PieceType.Queen) }
            ?: candidates.firstOrNull() ?: return false
        selected = null
        currentOnMove(move)
        return true
    }

    Canvas(
        modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .pointerInput(Unit) {
                detectTapGestures { at ->
                    val square = squareAt(at, size.width / 8f, currentPerspective) ?: return@detectTapGestures
                    val from = selected
                    selected = when {
                        from != null && play(from, square) -> null
                        canSelect(square) -> square
                        else -> null
                    }
                }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { at ->
                        val square = squareAt(at, size.width / 8f, currentPerspective)
                        val piece = square?.let { currentPosition[it] }
                        if (square != null && piece != null && canSelect(square)) {
                            selected = square
                            drag = Drag(square, piece, at)
                        }
                    },
                    onDrag = { change, amount ->
                        change.consume()
                        drag = drag?.let { Drag(it.from, it.piece, it.pointer + amount) }
                    },
                    onDragEnd = {
                        drag?.let { d ->
                            val to = squareAt(d.pointer, size.width / 8f, currentPerspective)
                            if (to != null && to != d.from) play(d.from, to)
                        }
                        drag = null
                    },
                    onDragCancel = { drag = null },
                )
            },
    ) {
        val cell = size.width / 8f
        val dragging = drag
        val targets = selected?.let { s -> legalMoves.filter { it.from == s }.map { it.to }.toSet() } ?: emptySet()

        for (rank in 0..7) for (file in 0..7) {
            val square = Square(file, rank)
            val origin = topLeft(square, cell, perspective)
            drawRect(if ((file + rank) % 2 == 0) Dark else Light, origin, Size(cell, cell))
            if (square == lastMove?.from || square == lastMove?.to) drawRect(LastMoveTint, origin, Size(cell, cell))
            if (square == selected) drawRect(SelectedTint, origin, Size(cell, cell))

            val piece = position[square]
            if (piece != null && square != dragging?.from) drawPiece(piece, origin + Offset(cell / 2, cell / 2), cell)
            if (square in targets) drawTarget(origin, cell, capture = piece != null)
        }
        if (dragging != null) drawPiece(dragging.piece, dragging.pointer, cell * 1.15f)
    }
}

private fun topLeft(square: Square, cell: Float, perspective: Color): Offset {
    val white = perspective == Color.White
    return Offset(
        x = (if (white) square.file else 7 - square.file) * cell,
        y = (if (white) 7 - square.rank else square.rank) * cell,
    )
}

/** The square under [at], or null when off the board. Inverse of [topLeft]. */
private fun squareAt(at: Offset, cell: Float, perspective: Color): Square? {
    if (at.x < 0 || at.y < 0) return null
    val col = (at.x / cell).toInt()
    val row = (at.y / cell).toInt()
    if (col > 7 || row > 7) return null
    val white = perspective == Color.White
    return Square(file = if (white) col else 7 - col, rank = if (white) 7 - row else row)
}

/** Placeholder piece: a disc. Real pieces replace this later. */
private fun DrawScope.drawPiece(piece: Piece, center: Offset, cell: Float) {
    drawCircle(
        color = if (piece.color == Color.White) UiColor.White else UiColor(0xFF222222),
        radius = cell * 0.36f,
        center = center,
    )
}

private fun DrawScope.drawTarget(origin: Offset, cell: Float, capture: Boolean) {
    val center = origin + Offset(cell / 2, cell / 2)
    if (capture) drawCircle(TargetTint, radius = cell * 0.47f, center = center, style = Stroke(width = cell * 0.08f))
    else drawCircle(TargetTint, radius = cell * 0.15f, center = center)
}
