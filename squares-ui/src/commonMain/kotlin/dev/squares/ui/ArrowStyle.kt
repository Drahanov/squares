package dev.squares.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/** How [BoardAnnotation.Arrow] is drawn. Pick a built-in one or draw your own. */
public fun interface ArrowStyle {
    /**
     * Draw an arrow along [points]: the middle of the source square, the corner of a knight move if there is one,
     * then the middle of the target square. [width] is the line thickness in pixels, [cell] the size of a square.
     */
    public fun DrawScope.draw(color: Color, points: List<Offset>, width: Float, cell: Float)

    public companion object {
        /** A wide line with a flat start, a crisp knight corner and a pointed head. */
        public val Sharp: ArrowStyle = ArrowStyle { color, points, width, cell -> drawSharp(color, points, width, cell) }
    }
}

private fun unit(v: Offset) = v / v.getDistance()

private fun DrawScope.drawSharp(color: Color, points: List<Offset>, width: Float, cell: Float) {
    val end = points.last()
    val into = unit(end - points[points.size - 2])
    val start = points[0] + unit(points[1] - points[0]) * (cell * 0.3f)
    val neck = end - into * (cell * 0.34f)
    val spine = listOf(start) + points.subList(1, points.size - 1) + neck

    // The two sides of the shaft; a knight corner is mitred.
    val sides = spine.indices.map { i ->
        val before = if (i > 0) unit(spine[i] - spine[i - 1]) else null
        val after = if (i < spine.lastIndex) unit(spine[i + 1] - spine[i]) else null
        var side = Offset.Zero
        for (d in listOfNotNull(before, after)) side += Offset(-d.y, d.x) * (width / 2)
        spine[i] + side to spine[i] - side
    }
    val across = Offset(-into.y, into.x) * (cell * 0.23f)
    val outline = sides.map { it.first } + (neck + across) + end + (neck - across) + sides.asReversed().map { it.second }

    val arrow = Path().apply {
        moveTo(outline[0].x, outline[0].y)
        for (p in outline.drop(1)) lineTo(p.x, p.y)
        close()
    }
    val canvas = drawContext.canvas
    canvas.saveLayer(Rect(0f, 0f, size.width, size.height), Paint().apply { alpha = color.alpha })
    drawPath(arrow, Color(0x593B3560), style = Stroke(cell * 0.03f)) // a faint edge, so white shows on pale squares
    drawPath(arrow, color.copy(alpha = 1f))
    canvas.restore()
}
