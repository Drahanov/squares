package dev.squares.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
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

    /** A small round badge in the corner of a square, e.g. a "!!" for a brilliant move. */
    public data class Mark(val square: Square, val badge: Badge) : BoardAnnotation
}

/**
 * A small white chip with a coloured [symbol] on it. Make your own, or use the standard
 * chess annotation symbols below (the "NAG" symbols used in PGN: !, !!, ?, ?? ...).
 */
public data class Badge(val symbol: String, val color: Color) {
    public companion object {
        public val Good: Badge = Badge("!", Color(0xFF2E9E5B))
        public val VeryGood: Badge = Badge("!!", Color(0xFF1B8C7E))
        public val Interesting: Badge = Badge("!?", Color(0xFF2D6BFF))
        public val Dubious: Badge = Badge("?!", Color(0xFFC98A00))
        public val Poor: Badge = Badge("?", Color(0xFFE0701F))
        public val VeryPoor: Badge = Badge("??", Color(0xFFCA3431))
    }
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
        val middle = drawArrow(a.color ?: theme.arrow, start, corner, end, cell, theme.arrowWidth * cell)
        if (a.badge != null && middle != null) drawBadge(measurer, theme, a.badge, middle, cell)
    }
}

/**
 * Drawn opaque into a layer and faded once, so the translucent colour never doubles up where shaft and head meet.
 * Rounded ends and a rounded head keep it soft. Returns the middle of the arrow (for a badge).
 */
private fun DrawScope.drawArrow(color: Color, rawStart: Offset, corner: Offset?, end: Offset, cell: Float, width: Float): Offset? {
    val last = corner ?: rawStart
    val length = (end - last).getDistance()
    if (length == 0f) return null
    val first = (corner ?: end) - rawStart
    val u1 = first / first.getDistance()
    val u2 = (end - last) / length
    val start = rawStart + u1 * (cell * 0.3f) // leave the source piece uncovered
    val n2 = Offset(-u2.y, u2.x)
    val round = cell * 0.05f
    val headLength = cell * 0.3f
    val headHalf = cell * 0.17f
    val base = end - u2 * headLength
    val tip = end - u2 * round // the rounded outline adds `round` back
    val shaft = Path().apply {
        moveTo(start.x, start.y)
        if (corner != null) lineTo(corner.x, corner.y)
        lineTo(base.x, base.y)
    }
    val head = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(base.x + n2.x * (headHalf - round), base.y + n2.y * (headHalf - round))
        lineTo(base.x - n2.x * (headHalf - round), base.y - n2.y * (headHalf - round))
        close()
    }
    val fade = Paint().apply { alpha = color.alpha }
    val canvas = drawContext.canvas
    canvas.saveLayer(Rect(0f, 0f, size.width, size.height), fade)
    val solid = color.copy(alpha = 1f)
    drawPath(shaft, solid, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(head, solid)
    drawPath(head, solid, style = Stroke(round * 2f, join = StrokeJoin.Round))
    canvas.restore()
    return corner ?: ((start + end) / 2f)
}

internal fun DrawScope.drawMarks(
    measurer: TextMeasurer, theme: BoardTheme, annotations: List<BoardAnnotation>, origin: (Square) -> Offset, cell: Float,
) {
    for (a in annotations) if (a is BoardAnnotation.Mark) {
        drawBadge(measurer, theme, a.badge, origin(a.square) + Offset(cell * 0.85f, cell * 0.15f), cell)
    }
}

private fun DrawScope.drawBadge(measurer: TextMeasurer, theme: BoardTheme, badge: Badge, center: Offset, cell: Float) {
    val radius = cell * 0.16f
    drawCircle(theme.badgeBorder, radius * 1.18f, center)
    drawCircle(theme.badgeFill, radius, center)
    val label = measurer.measure(
        badge.symbol,
        TextStyle(color = badge.color, fontSize = (cell * 0.17f).toSp(), fontWeight = FontWeight.ExtraBold),
    )
    drawText(label, topLeft = center - Offset(label.size.width / 2f, label.size.height / 2f))
}
