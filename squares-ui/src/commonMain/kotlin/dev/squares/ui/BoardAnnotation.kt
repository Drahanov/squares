package dev.squares.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import dev.squares.model.Square
import kotlin.math.abs

/**
 * Something drawn on top of the board. Plain data: pass a list to `Board(annotations = ...)`.
 * A `null` colour means "use the theme's colour".
 */
public sealed interface BoardAnnotation {
    /**
     * An arrow from one square to another, drawn over the pieces but starting beside the source piece.
     * Knight-shaped moves are drawn with an L-shaped arrow. An optional [badge] sits in the middle of the arrow.
     */
    public data class Arrow(val from: Square, val to: Square, val color: Color? = null, val badge: Badge? = null) : BoardAnnotation

    /** A coloured square, under the pieces. */
    public data class Highlight(val square: Square, val color: Color? = null) : BoardAnnotation

    /** A badge in the corner of a square, e.g. a "!!" for a brilliant move. */
    public data class Mark(val square: Square, val badge: Badge) : BoardAnnotation
}

internal fun DrawScope.drawHighlights(theme: BoardTheme, annotations: List<BoardAnnotation>, origin: (Square) -> Offset, cell: Float) {
    for (a in annotations) if (a is BoardAnnotation.Highlight) {
        drawRect(a.color ?: theme.highlight, origin(a.square), androidx.compose.ui.geometry.Size(cell, cell))
    }
}

internal fun DrawScope.drawArrows(measurer: TextMeasurer, theme: BoardTheme, annotations: List<BoardAnnotation>, origin: (Square) -> Offset, cell: Float) {
    val half = Offset(cell / 2, cell / 2)
    for (a in annotations) if (a is BoardAnnotation.Arrow) {
        val start = origin(a.from) + half
        val end = origin(a.to) + half
        val dFile = abs(a.to.file - a.from.file)
        val dRank = abs(a.to.rank - a.from.rank)
        val knight = (dFile == 1 && dRank == 2) || (dFile == 2 && dRank == 1)
        // A knight arrow goes along its long side first, then turns.
        val corner = if (knight) {
            if (dRank == 2) Offset(start.x, end.y) else Offset(end.x, start.y)
        } else null
        if (start == end) continue
        with(theme.arrowStyle) {
            draw(a.color ?: theme.arrow, listOfNotNull(start, corner, end), theme.arrowWidth * cell, cell)
        }
        if (a.badge != null) {
            with(theme.arrowBadgeStyle) { draw(a.badge, corner ?: ((start + end) / 2f), cell, theme, measurer) }
        }
    }
}

internal fun DrawScope.drawMarks(
    measurer: TextMeasurer, theme: BoardTheme, annotations: List<BoardAnnotation>, origin: (Square) -> Offset, cell: Float,
) {
    for (a in annotations) if (a is BoardAnnotation.Mark) {
        with(theme.badgeStyle) { draw(a.badge, origin(a.square) + Offset(cell * 0.85f, cell * 0.15f), cell, theme, measurer) }
    }
}
