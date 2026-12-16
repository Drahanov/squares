package dev.squares.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import dev.squares.model.Move
import dev.squares.model.Square
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

/** What an effect needs to know about the board it is drawn on. */
internal class EffectScene(val move: Move, val cell: Float, private val topLeftOf: (Square) -> Offset) {
    /** The top-left corner of [square]. */
    fun origin(square: Square): Offset = topLeftOf(square)

    /** The middle of [square]. */
    fun center(square: Square): Offset = topLeftOf(square) + Offset(cell / 2, cell / 2)
    val from: Offset get() = center(move.from)
    val to: Offset get() = center(move.to)
}

/**
 * Where and how a piece is drawn. [lift] is how high it is above the board (0 = standing on it),
 * which only moves its shadow further away.
 */
internal data class PiecePose(
    val center: Offset,
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val rotation: Float = 0f,
    val lift: Float = 0f,
)

/**
 * A short scene for one move. Pass it to `Board(effect = ...)` together with the position after [move].
 * Every new effect object plays once, even one for the same move as the last, so create it where the move
 * happens and keep it in state rather than building it inside a composable.
 */
public sealed class MoveEffect(public val move: Move) {
    /** How long the whole scene lasts. */
    public abstract val millis: Int

    /** When the piece lands; a captured piece stays on the board until then. */
    public abstract val impactMillis: Int

    /**
     * Holds the scene at one moment instead of playing it (null = play). Everything is drawn from the time
     * alone, so setting this frame by frame renders a smooth video.
     */
    public var frozenAtMillis: Int? by mutableStateOf(null)

    internal abstract fun pose(scene: EffectScene, time: Float): PiecePose

    /** Drawn over the standing pieces and under the moving one. */
    internal open fun DrawScope.shade(scene: EffectScene, time: Float) {}

    /** Drawn over everything. */
    internal open fun DrawScope.front(scene: EffectScene, time: Float) {}

    /** Moves a piece that is standing on [square], other than the moving one; null leaves it alone. */
    internal open fun bystander(scene: EffectScene, square: Square, time: Float): PiecePose? = null

    /** How much the camera is zoomed in on the square the piece lands on (1 = not at all). */
    internal open fun zoom(scene: EffectScene, time: Float): Float = 1f

    /** How far the whole board is turned, in degrees. */
    internal open fun tilt(scene: EffectScene, time: Float): Float = 0f

    /** How far the whole board is shaken. */
    internal open fun shake(scene: EffectScene, time: Float): Offset = Offset.Zero
}

/** How far [time] is between [start] and [end], from 0 to 1. */
private fun phase(time: Float, start: Int, end: Int) = ((time - start) / (end - start)).coerceIn(0f, 1f)

private fun ease(x: Float) = FastOutSlowInEasing.transform(x)

private fun between(a: Offset, b: Offset, x: Float) = a + (b - a) * x

/**
 * The board darkens, the piece lifts and spins once on its way over (the queen, say, or any piece), hangs for a moment, then drops heavily. The board shakes and a faint echo spreads from where it lands.
 */
public class SpotlightEffect(
    move: Move,
    private val light: Color = Color.White,
    private val dim: Color = Color(0xB30B0820),
) : MoveEffect(move) {
    override val millis: Int get() = 1600
    override val impactMillis: Int get() = 850

    internal override fun pose(scene: EffectScene, time: Float): PiecePose {
        val rise = ease(phase(time, 0, 200))
        val travel = ease(phase(time, 100, 600))
        val fall = phase(time, 720, impactMillis).let { it * it * it } // gathers speed
        val height = rise * (1f - fall)
        val size = 1f + 0.2f * height
        // The landing squashes it a little.
        val after = phase(time, impactMillis, impactMillis + 220)
        val squash = if (time < impactMillis) 0f else (1f - after) * cos(after * 3 * PI.toFloat()) * 0.14f
        return PiecePose(
            center = between(scene.from, scene.to, travel) -
                Offset(0f, scene.cell * 0.3f * height) + Offset(0f, scene.cell * squash * 0.4f),
            scaleX = size * (1f + squash),
            scaleY = size * (1f - squash),
            // One flat turn on the way, like a wheel. It is upright again before it falls.
            rotation = 360f * ease(phase(time, 100, 700)),
            lift = height,
        )
    }

    private fun darkness(time: Float) = phase(time, 0, 180) * (1f - phase(time, millis - 300, millis))

    // Flat and even: nothing glows around the piece.
    internal override fun DrawScope.shade(scene: EffectScene, time: Float) {
        darken(dim, darkness(time))
    }

    internal override fun DrawScope.front(scene: EffectScene, time: Float) {
        val p = phase(time, impactMillis, impactMillis + 450)
        if (p <= 0f || p >= 1f) return
        val spread = 1f - (1f - p) * (1f - p) * (1f - p)
        drawCircle(light.copy(alpha = (1f - p) * 0.3f), scene.cell * (0.5f + 2f * spread), scene.to, style = Stroke(scene.cell * 0.08f))
    }

    internal override fun shake(scene: EffectScene, time: Float): Offset {
        val p = phase(time, impactMillis, impactMillis + 250)
        if (p <= 0f || p >= 1f) return Offset.Zero
        val strength = (1f - p) * scene.cell * 0.12f
        return Offset(sin(p * 34f) * strength * 0.6f, cos(p * 27f) * strength)
    }
}

/**
 * The board darkens, the piece is lifted and comes down hard, and the squares of the colour it lands on
 * light up one ring after another, spreading out like a heavy wave.
 */
public class WaveEffect(
    move: Move,
    private val color: Color = Color(0xFF36E0C2),
    private val dim: Color = Color(0xA60B0820),
) : MoveEffect(move) {
    override val millis: Int get() = 1700
    override val impactMillis: Int get() = 480

    internal override fun pose(scene: EffectScene, time: Float): PiecePose {
        val travel = ease(phase(time, 0, 380))
        val rise = ease(phase(time, 0, 200))
        val fall = phase(time, 370, impactMillis).let { it * it * it } // gathers speed
        val height = rise * (1f - fall)
        val after = phase(time, impactMillis, impactMillis + 220)
        val squash = if (time < impactMillis) 0f else (1f - after) * cos(after * 3 * PI.toFloat()) * 0.16f
        val size = 1f + 0.2f * height
        return PiecePose(
            center = between(scene.from, scene.to, travel) - Offset(0f, scene.cell * 0.35f * height) +
                Offset(0f, scene.cell * squash * 0.4f),
            scaleX = size * (1f + squash),
            scaleY = size * (1f - squash),
            lift = height,
        )
    }

    // Drawn over the other pieces, so the light washes across them on the darkened board.
    internal override fun DrawScope.shade(scene: EffectScene, time: Float) {
        darken(dim, phase(time, 0, 180) * (1f - phase(time, millis - 350, millis)))
        if (time < impactMillis) return
        val parity = (scene.move.to.file + scene.move.to.rank) % 2
        for (rank in 0..7) for (file in 0..7) {
            if ((file + rank) % 2 != parity) continue
            val distance = hypot((file - scene.move.to.file).toFloat(), (rank - scene.move.to.rank).toFloat())
            val start = impactMillis + (distance * 75).toInt()
            val p = phase(time, start, start + 420)
            if (p <= 0f || p >= 1f) continue
            // Comes up fast and dies away slowly.
            val glow = sin(sqrt(p) * PI.toFloat())
            drawRect(color.copy(alpha = 0.45f * glow), scene.origin(Square(file, rank)), Size(scene.cell, scene.cell))
        }
    }

    internal override fun shake(scene: EffectScene, time: Float): Offset {
        val p = phase(time, impactMillis, impactMillis + 260)
        if (p <= 0f || p >= 1f) return Offset.Zero
        val strength = (1f - p) * scene.cell * 0.14f
        return Offset(sin(p * 30f) * strength * 0.5f, cos(p * 24f) * strength)
    }
}

/** A short, decaying shake starting at [start]. */
private fun jolt(time: Float, start: Int, millis: Int, strength: Float): Offset {
    val p = phase(time, start, start + millis)
    if (p <= 0f || p >= 1f) return Offset.Zero
    return Offset(sin(p * 32f) * 0.5f, cos(p * 26f)) * ((1f - p) * strength)
}

/** A small lift and a flat drop onto the target, shared by the effects where the other pieces do the talking. */
private fun hop(scene: EffectScene, time: Float, impact: Int): PiecePose {
    val travel = ease(phase(time, 0, impact - 80))
    val fall = phase(time, impact - 90, impact).let { it * it * it }
    val height = ease(phase(time, 0, 150)) * (1f - fall)
    val after = phase(time, impact, impact + 200)
    val squash = if (time < impact) 0f else (1f - after) * cos(after * 3 * PI.toFloat()) * 0.14f
    return PiecePose(
        between(scene.from, scene.to, travel) - Offset(0f, scene.cell * 0.3f * height) + Offset(0f, scene.cell * squash * 0.4f),
        scaleX = (1f + 0.2f * height) * (1f + squash),
        scaleY = (1f + 0.2f * height) * (1f - squash),
        lift = height,
    )
}

private fun EffectScene.distanceFromTarget(square: Square) =
    hypot((square.file - move.to.file).toFloat(), (square.rank - move.to.rank).toFloat())

/** The piece lands and the others hop one after another, nearest first. */
public class DominoEffect(move: Move) : MoveEffect(move) {
    override val millis: Int get() = 1600
    override val impactMillis: Int get() = 420

    internal override fun pose(scene: EffectScene, time: Float): PiecePose = hop(scene, time, impactMillis)

    internal override fun bystander(scene: EffectScene, square: Square, time: Float): PiecePose? {
        val distance = scene.distanceFromTarget(square)
        val start = impactMillis + (distance * 85).toInt()
        val p = phase(time, start, start + 340)
        if (p <= 0f || p >= 1f) return null
        // Up, down, and a little squash on landing. Far pieces hop lower.
        val up = sin((p / 0.75f).coerceAtMost(1f) * PI.toFloat())
        val squash = if (p > 0.75f) sin((p - 0.75f) * 4 * PI.toFloat()) * 0.14f else 0f
        val height = scene.cell * 0.42f * up / (1f + distance * 0.12f)
        return PiecePose(
            scene.center(square) - Offset(0f, height - scene.cell * squash * 0.4f),
            scaleX = 1f + squash,
            scaleY = 1f - squash,
            lift = up * 0.6f,
        )
    }

    internal override fun shake(scene: EffectScene, time: Float): Offset = jolt(time, impactMillis, 180, scene.cell * 0.06f)
}

/** The piece slams down and shoves its neighbours away; they spring back into place. */
public class PushEffect(move: Move) : MoveEffect(move) {
    override val millis: Int get() = 1300
    override val impactMillis: Int get() = 420

    internal override fun pose(scene: EffectScene, time: Float): PiecePose = hop(scene, time, impactMillis)

    internal override fun bystander(scene: EffectScene, square: Square, time: Float): PiecePose? {
        val distance = scene.distanceFromTarget(square)
        val start = impactMillis + (distance * 40).toInt()
        val p = phase(time, start, start + 550)
        if (p <= 0f || p >= 1f || distance > 4f) return null
        val away = scene.center(square) - scene.to
        val way = away / away.getDistance()
        // A damped spring: out fast, back past its square, then still.
        val swing = sin(p * 3 * PI.toFloat()) * (1f - p) * (1f - p)
        val push = scene.cell * 0.75f * swing / (0.6f + distance * 0.5f)
        return PiecePose(scene.center(square) + way * push, rotation = way.x * swing * 30f / distance)
    }

    internal override fun shake(scene: EffectScene, time: Float): Offset = jolt(time, impactMillis, 240, scene.cell * 0.11f)
}

/** The other pieces drift off the board as if weightless, hang there, then all crash down together. */
public class FloatEffect(move: Move) : MoveEffect(move) {
    override val millis: Int get() = 1800
    override val impactMillis: Int get() = 1150

    // The moving piece travels while the others hang, and lands with them.
    internal override fun pose(scene: EffectScene, time: Float): PiecePose = hop(scene, time - 700, impactMillis - 700)

    internal override fun bystander(scene: EffectScene, square: Square, time: Float): PiecePose? {
        val after = phase(time, impactMillis, impactMillis + 220)
        if (after >= 1f) return null
        val seed = square.rank * 8 + square.file
        val rise = ease(phase(time, (noise(seed, 1) * 200).toInt(), 750))
        val fall = phase(time, impactMillis - 120, impactMillis).let { it * it }
        val height = rise * (1f - fall)
        val squash = if (time < impactMillis) 0f else (1f - after) * cos(after * 3 * PI.toFloat()) * 0.18f
        val drift = sin(time / 190f + noise(seed, 2) * 6f) * height
        return PiecePose(
            scene.center(square) + Offset(
                drift * scene.cell * 0.05f,
                -height * scene.cell * (0.3f + 0.25f * noise(seed, 3)) + scene.cell * squash * 0.4f,
            ),
            scaleX = 1f + squash,
            scaleY = 1f - squash,
            rotation = drift * 12f,
            lift = height * 0.15f, // keeps each shadow close under its own piece
        )
    }

    internal override fun shake(scene: EffectScene, time: Float): Offset = jolt(time, impactMillis, 260, scene.cell * 0.13f)
}

/** The camera pushes in on the move, holds while the piece comes down, hits, and pulls back out. */
public class ZoomEffect(move: Move) : MoveEffect(move) {
    override val millis: Int get() = 1700
    override val impactMillis: Int get() = 750

    internal override fun pose(scene: EffectScene, time: Float): PiecePose = hop(scene, time - 250, impactMillis - 250)

    internal override fun zoom(scene: EffectScene, time: Float): Float {
        val into = ease(phase(time, 0, 500))
        val punch = sin(phase(time, impactMillis, impactMillis + 220) * PI.toFloat()) * 0.18f
        val out = ease(phase(time, millis - 450, millis))
        return 1f + (0.8f * into + punch) * (1f - out)
    }

    internal override fun shake(scene: EffectScene, time: Float): Offset = jolt(time, impactMillis, 220, scene.cell * 0.08f)
}

/** The pieces near the path lean out of the way as the piece rushes past them. */
public class PartEffect(move: Move) : MoveEffect(move) {
    override val millis: Int get() = 1100
    override val impactMillis: Int get() = 550

    private fun along(time: Float) = ease(phase(time, 80, impactMillis))

    internal override fun pose(scene: EffectScene, time: Float): PiecePose = PiecePose(between(scene.from, scene.to, along(time)))

    internal override fun bystander(scene: EffectScene, square: Square, time: Float): PiecePose? {
        val line = scene.to - scene.from
        val length = line.getDistance()
        val way = line / length
        val off = scene.center(square) - scene.from
        val alongPath = (off.x * way.x + off.y * way.y).coerceIn(0f, length)
        val aside = scene.center(square) - (scene.from + way * alongPath)
        val distance = aside.getDistance() / scene.cell
        if (distance > 2f) return null
        // It reacts when the moving piece draws level with it, then settles back.
        val passing = 80 + (impactMillis - 80) * (alongPath / length)
        val p = phase(time, passing.toInt() - 120, passing.toInt() + 420)
        if (p <= 0f || p >= 1f) return null
        val strength = sin(p * PI.toFloat()) / (0.7f + distance)
        // A piece standing right on the path steps to its left.
        val side = if (distance > 0.05f) aside / aside.getDistance() else Offset(-way.y, way.x)
        return PiecePose(scene.center(square) + side * (scene.cell * 0.45f * strength), rotation = side.x * 28f * strength)
    }
}

/** The board is weighed down on the side the piece lands, rocks back and forth and levels out. */
public class SeesawEffect(move: Move) : MoveEffect(move) {
    override val millis: Int get() = 1700
    override val impactMillis: Int get() = 420

    internal override fun pose(scene: EffectScene, time: Float): PiecePose = hop(scene, time, impactMillis)

    private fun swing(time: Float): Float {
        val p = phase(time, impactMillis, millis)
        return if (p <= 0f) 0f else sin(p * 5 * PI.toFloat()) * (1f - p) * (1f - p)
    }

    private fun side() = if (move.to.file >= 4) 1f else -1f

    internal override fun tilt(scene: EffectScene, time: Float): Float = side() * swing(time) * 9f

    // Everything slides a little downhill.
    internal override fun bystander(scene: EffectScene, square: Square, time: Float): PiecePose? {
        val slide = side() * swing(time)
        if (slide == 0f) return null
        return PiecePose(scene.center(square) + Offset(slide * scene.cell * 0.22f, 0f))
    }
}

private fun DrawScope.darken(color: Color, amount: Float) =
    drawRect(color.copy(alpha = color.alpha * amount), Offset(-size.width, -size.height), size * 3f)

/** A repeatable "random" number from 0 to 1, so a moment always looks the same. */
private fun noise(i: Int, salt: Int): Float {
    val v = sin(i * 127.1f + salt * 311.7f) * 43758.55f
    return v - floor(v)
}
