package dev.squares.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color as UiColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import dev.squares.model.BoardState
import dev.squares.model.Color
import dev.squares.model.Square

private val Light = UiColor(0xFFEEEED2)
private val Dark = UiColor(0xFF769656)
private val LastMove = UiColor(0x66F6F669)
private val Selected = UiColor(0x8814551E)
private val Target = UiColor(0x55000000)

/** Draws [state]: squares, last move, selection, legal targets, placeholder discs for pieces. */
@Composable
public fun Board(state: BoardState, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().aspectRatio(1f)) {
        val cell = size.width / 8f
        val white = state.perspective == Color.White
        fun topLeft(square: Square) = Offset(
            x = (if (white) square.file else 7 - square.file) * cell,
            y = (if (white) 7 - square.rank else square.rank) * cell,
        )

        for (rank in 0..7) for (file in 0..7) {
            val square = Square(file, rank)
            val origin = topLeft(square)
            drawRect(if ((file + rank) % 2 == 0) Dark else Light, origin, Size(cell, cell))
            if (square == state.lastMove?.from || square == state.lastMove?.to) {
                drawRect(LastMove, origin, Size(cell, cell))
            }
            if (square == state.selection?.square) drawRect(Selected, origin, Size(cell, cell))

            val piece = state.position[square]
            if (piece != null) {
                drawCircle(
                    color = if (piece.color == Color.White) UiColor.White else UiColor(0xFF222222),
                    radius = cell * 0.36f,
                    center = origin + Offset(cell / 2, cell / 2),
                )
            }
            if (state.selection?.targets?.contains(square) == true) drawTarget(origin, cell, capture = piece != null)
        }
    }
}

private fun DrawScope.drawTarget(origin: Offset, cell: Float, capture: Boolean) {
    val center = origin + Offset(cell / 2, cell / 2)
    if (capture) {
        drawCircle(Target, radius = cell * 0.47f, center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = cell * 0.08f))
    } else {
        drawCircle(Target, radius = cell * 0.15f, center = center)
    }
}
