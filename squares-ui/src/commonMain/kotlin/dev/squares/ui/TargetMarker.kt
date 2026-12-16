package dev.squares.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate

/**
 * How a free square the selected piece can go to is marked. Pick a built-in one or draw your own:
 *
 * ```
 * BoardTheme(targetMarker = TargetMarker { color, origin, cell ->
 *     drawCircle(color, radius = cell * 0.4f, center = origin + Offset(cell / 2, cell / 2), style = Stroke(cell * 0.06f))
 * })
 * ```
 */
public fun interface TargetMarker {
    /** Draw on the square of size [cell] whose top-left is [origin]; [color] is [BoardTheme.legalMove]. */
    public fun DrawScope.draw(color: Color, origin: Offset, cell: Float)

    public companion object {
        /** Tints the whole square. */
        public val Square: TargetMarker = TargetMarker { color, origin, cell -> drawRect(color, origin, Size(cell, cell)) }

        /** A small dot in the middle. */
        public val Dot: TargetMarker = TargetMarker { color, origin, cell ->
            drawCircle(color, radius = cell * 0.15f, center = origin + Offset(cell / 2, cell / 2))
        }

        /** A small rounded diamond in the middle. */
        public val Diamond: TargetMarker = TargetMarker { color, origin, cell ->
            val center = origin + Offset(cell / 2, cell / 2)
            val side = cell * 0.22f
            rotate(45f, center) {
                drawRoundRect(color, center - Offset(side / 2, side / 2), Size(side, side), CornerRadius(side * 0.28f))
            }
        }
    }
}
