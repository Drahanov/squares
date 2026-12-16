package dev.squares.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import kotlin.math.PI
import kotlin.math.sin

/**
 * A sign on a square or an arrow: a [symbol] or an [icon] in [color], with an optional text [label] such as
 * "Queen sacrifice!". Make your own, or use the standard chess annotation symbols below (the "NAG" symbols
 * used in PGN: !, !!, ?, ?? ...).
 */
public data class Badge(
    val symbol: String,
    val color: Color,
    val icon: BadgeIcon? = null,
    val label: String? = null,
) {
    public companion object {
        /** For the mated king. */
        public val Checkmate: Badge = Badge("#", Color(0xFFCA3431), label = "Checkmate")
        public val Good: Badge = Badge("!", Color(0xFF2E9E5B))
        public val VeryGood: Badge = Badge("!!", Color(0xFF1B8C7E))
        public val Interesting: Badge = Badge("!?", Color(0xFF2D6BFF))
        public val Dubious: Badge = Badge("?!", Color(0xFFC98A00))
        public val Poor: Badge = Badge("?", Color(0xFFE0701F))
        public val VeryPoor: Badge = Badge("??", Color(0xFFCA3431))
    }
}

/** A picture for a [Badge]. Pick a built-in one or draw your own. */
public fun interface BadgeIcon {
    /** Draw in [color], inside a square of side [size] centred at [center]. */
    public fun DrawScope.draw(color: Color, center: Offset, size: Float)

    public companion object {
        public val Bolt: BadgeIcon = pathIcon("M58 4 L18 58 H44 L38 96 L82 38 H54 Z")
        public val Crown: BadgeIcon = pathIcon("M8 28 L31 48 L50 14 L69 48 L92 28 L82 72 H18 Z M18 78 H82 V90 H18 Z")
        public val Star: BadgeIcon = pathIcon("M50 4 L62 36 L96 38 L69 59 L79 93 L50 73 L21 93 L31 59 L4 38 L38 36 Z")
        public val ThumbsDown: BadgeIcon = pathIcon(
            "M6 10 H24 V58 H6 Z M30 10 H74 Q84 10 86 20 L94 50 Q96 62 84 62 H62 L66 82 Q68 96 56 96 L44 70 L30 58 Z",
        )

        /** An icon from SVG path data drawn in a 100 x 100 box. */
        public fun pathIcon(data: String): BadgeIcon {
            val path = PathParser().parsePathString(data).toPath()
            return BadgeIcon { color, center, size ->
                withTransform({
                    translate(center.x - size / 2, center.y - size / 2)
                    scale(size / 100f, size / 100f, pivot = Offset.Zero)
                }) { drawPath(path, color) }
            }
        }
    }
}

/** How a [Badge] looks. Pick a built-in one or draw your own. */
public fun interface BadgeStyle {
    /**
     * Draw [badge] around [center] on a board whose squares are [cell] wide. [progress] runs from 0 to 1
     * while the badge appears (see [BoardAnimations.badge]); ignore it to show the badge at once.
     */
    public fun DrawScope.draw(badge: Badge, center: Offset, cell: Float, theme: BoardTheme, measurer: TextMeasurer, progress: Float)

    public companion object {
        /** A small round chip in [AnnotationStyle.badgeFill] with a coloured sign. It shows no label. */
        public val Chip: BadgeStyle = BadgeStyle { badge, center, cell, theme, measurer, progress ->
            val radius = cell * 0.17f
            val at = inside(center, radius * 1.18f)
            popped(progress, at) {
                drawCircle(theme.annotations.badgeBorder, radius * 1.18f, at)
                drawCircle(theme.annotations.badgeFill, radius, at)
                drawSign(badge, badge.color, at, cell, measurer)
            }
        }

        /**
         * A rounded square filled with the badge colour. A label sits in a pill that runs out of it to the left,
         * or to the right when there is no room.
         */
        public val Filled: BadgeStyle = BadgeStyle { badge, center, cell, _, measurer, progress ->
            val side = cell * 0.4f
            val at = inside(center, side / 2)
            // Light colours (yellow) take dark writing and a dark rim, the others white.
            val ink = if (badge.color.luminance() > 0.4f) Color(0xFF2B2140) else Color.White
            // The chip pops in first, then the label slides out of it.
            val slide = ((progress - 0.35f) / 0.65f).coerceIn(0f, 1f)
            badge.label?.let { drawLabel(badge.color, ink, it, at, side, cell, measurer, FastOutSlowInEasing.transform(slide)) }
            val corner = CornerRadius(side * 0.3f)
            val topLeft = at - Offset(side / 2, side / 2)
            popped((progress / 0.6f).coerceAtMost(1f), at) {
                drawRoundRect(badge.color, topLeft, Size(side, side), corner)
                drawRoundRect(ink, topLeft, Size(side, side), corner, style = Stroke(cell * 0.03f))
                drawSign(badge, ink, at, cell, measurer)
            }
        }
    }
}

private fun DrawScope.drawLabel(
    color: Color, ink: Color, label: String, chip: Offset, side: Float, cell: Float, measurer: TextMeasurer, shown: Float,
) {
    if (shown <= 0f) return
    val text = measurer.measure(
        label.uppercase(),
        TextStyle(color = ink, fontSize = (cell * 0.16f).toSp(), fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic),
    )
    val height = side * 0.76f
    val pad = cell * 0.11f
    val width = text.size.width + 2 * pad + side / 2
    val toLeft = chip.x - width >= 0f
    val left = if (toLeft) chip.x - width else chip.x
    val topLeft = Offset(left, chip.y - height / 2)
    clipRect(
        left = if (toLeft) chip.x - (chip.x - left + cell * 0.05f) * shown else chip.x,
        right = if (toLeft) chip.x else chip.x + (width + cell * 0.05f) * shown,
        top = 0f,
        bottom = size.height,
    ) {
        drawRoundRect(color, topLeft, Size(width, height), CornerRadius(height / 2))
        drawRoundRect(ink, topLeft, Size(width, height), CornerRadius(height / 2), style = Stroke(cell * 0.022f))
        val textLeft = if (toLeft) left + pad else chip.x + side / 2 + pad * 0.6f
        drawText(text, topLeft = Offset(textLeft, chip.y - text.size.height / 2f))
    }
}

/** Grows [block] from nothing around [pivot], slightly past full size before it settles. */
private fun DrawScope.popped(progress: Float, pivot: Offset, block: DrawScope.() -> Unit) {
    if (progress <= 0f) return
    val size = if (progress >= 1f) 1f else progress + 0.35f * sin(progress * PI.toFloat())
    scale(size, size, pivot) { block() }
}

/** [center] moved so that something reaching [reach] around it stays on the board. */
private fun DrawScope.inside(center: Offset, reach: Float) =
    Offset(center.x.coerceIn(reach, size.width - reach), center.y.coerceIn(reach, size.height - reach))

private fun DrawScope.drawSign(badge: Badge, color: Color, center: Offset, cell: Float, measurer: TextMeasurer) {
    val icon = badge.icon
    if (icon != null) {
        with(icon) { draw(color, center, cell * 0.22f) }
        return
    }
    val text = measurer.measure(
        badge.symbol,
        TextStyle(color = color, fontSize = (cell * 0.19f).toSp(), fontWeight = FontWeight.ExtraBold),
    )
    drawText(text, topLeft = center - Offset(text.size.width / 2f, text.size.height / 2f))
}
