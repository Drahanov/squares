package dev.squares.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/* The soft shapes the effects are painted with. Nothing here has a hard outline. */

/** A repeatable "random" number from 0 to 1, so a moment always looks the same. */
internal fun noise(i: Int, salt: Int): Float {
    val v = sin(i * 127.1f + salt * 311.7f) * 43758.55f
    return v - kotlin.math.floor(v)
}

internal fun DrawScope.glow(color: Color, center: Offset, radius: Float) {
    if (radius <= 0f || color.alpha <= 0f) return
    val brush = Brush.radialGradient(
        0f to color, 0.45f to color.copy(alpha = color.alpha * 0.45f), 1f to color.copy(alpha = 0f),
        center = center, radius = radius,
    )
    drawCircle(brush, radius, center)
}

/** A ring of light, bright in the middle of its band and fading to both sides. */
internal fun DrawScope.softRing(color: Color, center: Offset, radius: Float, thickness: Float) {
    if (radius <= 0f || color.alpha <= 0f) return
    val outer = radius + thickness / 2
    val inner = ((radius - thickness) / outer).coerceIn(0f, 0.97f)
    val middle = (radius / outer).coerceIn(inner + 0.01f, 0.99f)
    val clear = color.copy(alpha = 0f)
    drawCircle(Brush.radialGradient(0f to clear, inner to clear, middle to color, 1f to clear, center = center, radius = outer), outer, center)
}

/** A tapered trail of light from [tail] (nothing) to [head] (full width), with a wider haze around it. */
internal fun DrawScope.streak(color: Color, tail: Offset, head: Offset, width: Float) {
    val length = (head - tail).getDistance()
    if (length < 1f || color.alpha <= 0f) return
    val way = (head - tail) / length
    val across = Offset(-way.y, way.x)
    for ((spread, strength) in listOf(1.8f to 0.25f, 1f to 0.6f, 0.35f to 1f)) {
        val half = across * (width * spread / 2)
        val path = Path().apply {
            moveTo(tail.x, tail.y)
            lineTo(head.x + half.x, head.y + half.y)
            quadraticTo(head.x + way.x * width * spread * 0.6f, head.y + way.y * width * spread * 0.6f, head.x - half.x, head.y - half.y)
            close()
        }
        val tint = if (spread < 0.5f) Color.White else color
        drawPath(path, Brush.linearGradient(listOf(tint.copy(alpha = 0f), tint.copy(alpha = color.alpha * strength)), tail, head))
    }
}

/** Sparks thrown out from [center]; [p] runs from 0 to 1. They slow down, fall a little and burn out. */
internal fun DrawScope.sparks(color: Color, center: Offset, cell: Float, p: Float, count: Int = 18, salt: Int = 1) {
    if (p <= 0f || p >= 1f) return
    val out = 1f - (1f - p) * (1f - p) * (1f - p)
    for (i in 0 until count) {
        val angle = (i + noise(i, salt)) / count * 2 * PI.toFloat()
        val way = Offset(cos(angle), sin(angle))
        val reach = cell * (0.7f + 1.3f * noise(i, salt + 1))
        val at = center + way * (cell * 0.3f + reach * out) + Offset(0f, cell * 0.7f * p * p)
        val size = cell * (0.035f + 0.045f * noise(i, salt + 2)) * (1f - p)
        streak(color.copy(alpha = 1f - p), at - way * (reach * 0.28f * (1f - p)), at, size * 1.6f)
        glow(color.copy(alpha = 0.7f * (1f - p)), at, size * 3f)
        drawCircle(Color.White.copy(alpha = 1f - p), size * 0.6f, at)
    }
}

/** Puffs rolling out sideways from the foot of a piece that has just landed. */
internal fun DrawScope.dust(center: Offset, cell: Float, p: Float, color: Color = Color(0xFFF3EEFF)) {
    if (p <= 0f || p >= 1f) return
    val out = 1f - (1f - p) * (1f - p)
    for (i in 0 until 12) {
        val side = if (i % 2 == 0) 1f else -1f
        val reach = cell * (0.25f + 0.7f * noise(i, 7))
        val at = center + Offset(side * (cell * 0.15f + reach * out), cell * (0.36f - 0.22f * out * noise(i, 8)))
        glow(color.copy(alpha = 0.5f * (1f - p)), at, cell * (0.1f + 0.2f * noise(i, 9)) * (0.6f + out))
    }
}

/** Darkens everything, less around [focus] so the eye goes there. */
internal fun DrawScope.spotlight(color: Color, focus: Offset, cell: Float, amount: Float) {
    if (amount <= 0f) return
    val full = color.copy(alpha = color.alpha * amount)
    val brush = Brush.radialGradient(
        0f to color.copy(alpha = color.alpha * amount * 0.25f), 0.35f to full.copy(alpha = full.alpha * 0.85f), 1f to full,
        center = focus, radius = cell * 6f,
    )
    drawRect(brush, Offset(-size.width, -size.height), Size(size.width * 3, size.height * 3))
}
