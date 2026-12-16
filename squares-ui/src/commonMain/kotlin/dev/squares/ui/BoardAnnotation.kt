package dev.squares.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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

internal fun DrawScope.drawHighlights(
    theme: BoardTheme, annotations: List<BoardAnnotation>, origin: (Square) -> Offset, cell: Float,
    appear: (BoardAnnotation) -> Float,
) {
    for (a in annotations) if (a is BoardAnnotation.Highlight) {
        val color = a.color ?: theme.annotations.highlight
        drawRect(color.copy(alpha = color.alpha * appear(a)), origin(a.square), Size(cell, cell))
    }
}

/** The first [fraction] of the way along [points], never shorter than [shortest] so the head has room. */
private fun grow(points: List<Offset>, fraction: Float, shortest: Float): List<Offset> {
    if (fraction >= 1f) return points
    val total = points.zipWithNext { a, b -> (b - a).getDistance() }.sum()
    var left = shortest.coerceAtMost(total) + (total - shortest.coerceAtMost(total)) * fraction
    val grown = mutableListOf(points.first())
    for ((a, b) in points.zipWithNext()) {
        val length = (b - a).getDistance()
        if (left >= length) {
            grown += b
            left -= length
        } else {
            if (left > 0f) grown += a + (b - a) * (left / length)
            break
        }
    }
    return grown
}

internal fun DrawScope.drawArrows(
    measurer: TextMeasurer, theme: BoardTheme, annotations: List<BoardAnnotation>, origin: (Square) -> Offset, cell: Float,
    appear: (BoardAnnotation) -> Float,
) {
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
        // With a badge, the arrow grows first and the badge pops in after it.
        val arrowTime = theme.animations.arrow.toFloat()
        val badgeTime = if (a.badge != null) theme.animations.badge.toFloat() else 0f
        val time = appear(a) * (arrowTime + badgeTime)
        val grown = if (time >= arrowTime) 1f else FastOutSlowInEasing.transform(time / arrowTime)
        with(theme.annotations.arrowStyle) {
            val points = grow(listOfNotNull(start, corner, end), grown, cell * 0.75f)
            draw(a.color ?: theme.annotations.arrow, points, theme.annotations.arrowWidth * cell, cell)
        }
        val badgeProgress = if (badgeTime <= 0f) 1f else ((time - arrowTime) / badgeTime).coerceIn(0f, 1f)
        if (a.badge != null && time >= arrowTime) {
            with(theme.annotations.arrowBadgeStyle) { draw(a.badge, corner ?: ((start + end) / 2f), cell, theme, measurer, badgeProgress) }
        }
    }
}

internal fun DrawScope.drawMarks(
    measurer: TextMeasurer, theme: BoardTheme, annotations: List<BoardAnnotation>, origin: (Square) -> Offset, cell: Float,
    appear: (BoardAnnotation) -> Float,
) {
    for (a in annotations) if (a is BoardAnnotation.Mark) {
        val at = origin(a.square) + Offset(cell * 0.85f, cell * 0.15f)
        with(theme.annotations.badgeStyle) { draw(a.badge, at, cell, theme, measurer, appear(a)) }
    }
}
