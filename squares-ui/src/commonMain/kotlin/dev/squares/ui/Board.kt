package dev.squares.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color as UiColor
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import dev.squares.model.Color
import dev.squares.model.Move
import dev.squares.model.Piece
import dev.squares.model.PieceType
import dev.squares.model.Position
import dev.squares.model.Promotion
import dev.squares.model.Square
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val PromotionChoices = listOf(PieceType.Queen, PieceType.Knight, PieceType.Rook, PieceType.Bishop)

private typealias Progress = Animatable<Float, AnimationVector1D>

/** A piece sliding from [from] to [to] after the position changed. */
private class Slide(val from: Square, val to: Square, val piece: Piece)

/** A piece that is no longer on [square] because it was captured. */
private class Captured(val square: Square, val piece: Piece)

/** What happened between two positions. */
private class Change(val slides: List<Slide> = emptyList(), val captured: List<Captured> = emptyList())

/** What the board remembers between positions, for the animations. */
private class Memory(var position: Position? = null, var skipSlide: Boolean = false)

private fun distance(a: Square, b: Square) = maxOf(abs(a.file - b.file), abs(a.rank - b.rank))

/** Which pieces moved and which were captured between [old] and [new]. Empty for big jumps (new game, loaded position). */
private fun findChange(old: Position, new: Position, lastMove: Move?): Change {
    val all = (0..7).flatMap { rank -> (0..7).map { file -> Square(file, rank) } }
    val changed = all.filter { old[it] != new[it] }
    if (changed.isEmpty() || changed.size > 4) return Change()
    val used = mutableSetOf<Square>()
    val slides = mutableListOf<Slide>()
    for (to in changed) {
        val piece = new[to] ?: continue
        val from = changed.filter { it != to && it !in used && old[it] == piece && new[it] != piece }
            .minByOrNull { distance(it, to) }
            ?: lastMove?.takeIf { it.to == to && old[it.from] != null && it.from !in used }?.from // promotion: pawn becomes another piece
            ?: continue
        used += from
        slides += Slide(from, to, piece)
    }
    // Whatever stood on a changed square and did not move away was taken (also covers en passant).
    val captured = if (slides.isEmpty()) emptyList() else changed.filter { it !in used }.mapNotNull { square ->
        old[square]?.let { Captured(square, it) }
    }
    return Change(slides, captured)
}

private class Drag(val from: Square, val piece: Piece, val pointer: Offset)

/** A dropped piece on its way back from [at] to [square]. */
private class Return(val square: Square, val piece: Piece, val at: Offset, val progress: Progress)

/** A pawn reached the last rank on [to]; waiting for the user to pick one of [moves] (one per piece). */
private class Promoting(val to: Square, val color: Color, val moves: List<Move>)

/** A value that runs from 0 to 1 once for every new [keys], after [delayMillis]. */
@Composable
private fun rememberProgress(vararg keys: Any?, millis: Int, delayMillis: Int = 0): Progress {
    val progress = remember(*keys) { Animatable(if (millis <= 0) 1f else 0f) }
    LaunchedEffect(progress) {
        if (progress.value < 1f) {
            delay(delayMillis.toLong())
            progress.animateTo(1f, tween(millis, easing = LinearEasing))
        }
    }
    return progress
}

/** How long the animation of this kind of annotation takes. */
private fun BoardAnimations.millis(annotation: BoardAnnotation) = when (annotation) {
    is BoardAnnotation.Arrow -> arrow + if (annotation.badge != null) badge else 0
    is BoardAnnotation.Mark -> badge
    is BoardAnnotation.Highlight -> highlight
}

/**
 * A chess board. Give it a [position] and the [legalMoves] to allow; when the user plays one
 * (tap piece, tap target, or drag), [onMove] is called. With no [legalMoves] the board is view-only.
 * The board knows no rules: update [position] yourself after [onMove], and pass the king's square as
 * [check] when it is in check.
 * When a pawn reaches the last rank the board asks which piece to promote to, right on the board.
 * Changes are animated, see [BoardTheme.animations].
 * [annotations] draws highlights, arrows and badges on top.
 * [effect] plays a short scene for one move, see [MoveEffect]; set [effectMillis] to hold it at one moment.
 */
@Composable
public fun Board(
    position: Position,
    modifier: Modifier = Modifier,
    legalMoves: List<Move> = emptyList(),
    lastMove: Move? = null,
    annotations: List<BoardAnnotation> = emptyList(),
    perspective: Color = Color.White,
    theme: BoardTheme = BoardTheme(),
    check: Square? = null,
    effect: MoveEffect? = null,
    effectMillis: Int? = null,
    onMove: (Move) -> Unit = {},
) {
    val currentPosition by rememberUpdatedState(position)
    val currentMoves by rememberUpdatedState(legalMoves)
    val currentPerspective by rememberUpdatedState(perspective)
    val currentOnMove by rememberUpdatedState(onMove)
    val currentAnimations by rememberUpdatedState(theme.animations)
    val animations = theme.animations
    val textMeasurer = rememberTextMeasurer()
    val scope = rememberCoroutineScope()
    var selected by remember { mutableStateOf<Square?>(null) }
    var drag by remember { mutableStateOf<Drag?>(null) }
    var returning by remember { mutableStateOf<Return?>(null) }
    var landed by remember { mutableStateOf<Square?>(null) }
    var promoting by remember { mutableStateOf<Promoting?>(null) }

    val memory = remember { Memory() }
    var skipped = false
    val change = remember(position) {
        val old = memory.position
        memory.position = position
        skipped = memory.skipSlide
        memory.skipSlide = false
        if (old == null) return@remember Change()
        val found = findChange(old, position, lastMove)
        // A dropped piece is already where it belongs, so only its victim is animated.
        if (skipped) Change(captured = found.captured) else found
    }
    val moveProgress = remember(position) { Animatable(if (change.slides.isEmpty() || animations.move <= 0) 1f else 0f) }
    // The victim is gone by the time the attacker is two thirds through its slide, so the two never pile up.
    val captureDelay = if (change.slides.isEmpty()) 0 else (animations.move * 2 / 3 - animations.capture).coerceAtLeast(0)
    val captureProgress = rememberProgress(
        position, millis = if (change.captured.isEmpty()) 0 else animations.capture, delayMillis = captureDelay,
    )

    // A new position (move played, or changed from outside) closes anything half-done and slides the pieces.
    LaunchedEffect(position) {
        selected = null
        promoting = null
        returning = null
        moveProgress.animateTo(1f, tween(animations.move, easing = FastOutSlowInEasing))
    }

    val selectionFade = rememberProgress(selected, millis = animations.highlight)
    val lastMoveFade = rememberProgress(lastMove, millis = animations.highlight)
    val liftProgress = rememberProgress(drag?.from, millis = if (drag == null) 0 else animations.lift)
    val landProgress = rememberProgress(landed, position, millis = if (landed == null) 0 else animations.lift)
    val checkProgress = rememberProgress(check, position, millis = if (check == null) 0 else animations.check, delayMillis = animations.move)
    val unfold = rememberProgress(promoting, millis = if (promoting == null) 0 else animations.promotion)

    val effectClock = remember(effect) { Animatable(0f) }
    LaunchedEffect(effect) {
        if (effect != null) effectClock.animateTo(effect.millis.toFloat(), tween(effect.millis, easing = LinearEasing))
    }

    // Each annotation animates when it first shows up; those already there stay put.
    val appearing = remember { mutableMapOf<BoardAnnotation, Progress>() }
    remember(annotations) {
        appearing.keys.retainAll(annotations.toSet())
        for (a in annotations) appearing.getOrPut(a) { Animatable(if (animations.millis(a) <= 0) 1f else 0f) }
    }
    LaunchedEffect(annotations) {
        for ((annotation, progress) in appearing) if (progress.value < 1f) {
            launch { progress.animateTo(1f, tween(animations.millis(annotation), easing = LinearEasing)) }
        }
    }

    // The side to move is whoever owns the pieces in legalMoves. Its pieces can be picked even without moves.
    fun canSelect(square: Square): Boolean {
        val mover = currentMoves.firstOrNull()?.let { currentPosition[it.from]?.color } ?: return false
        return currentPosition[square]?.color == mover
    }

    fun play(from: Square, to: Square): Boolean {
        val candidates = currentMoves.filter { it.from == from && it.to == to }
        val move = candidates.firstOrNull() ?: return false
        if (move.promotion is Promotion.Promote) {
            promoting = Promoting(to, currentPosition[from]?.color ?: return false, candidates)
            return true
        }
        selected = null
        currentOnMove(move)
        return true
    }

    fun sendBack(drag: Drag) {
        val millis = currentAnimations.snapBack
        if (millis <= 0) return
        val back = Return(drag.from, drag.piece, drag.pointer, Animatable(0f))
        returning = back
        scope.launch {
            back.progress.animateTo(1f, tween(millis, easing = FastOutSlowInEasing))
            if (returning === back) returning = null
        }
    }

    Canvas(
        modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .pointerInput(Unit) {
                detectTapGestures { at ->
                    landed = null
                    promoting?.let { p ->
                        val choice = PromotionChoices.indices.firstOrNull { i ->
                            val o = choiceOrigin(p.to, i, size.width / 8f, currentPerspective)
                            at.x >= o.x && at.x < o.x + size.width / 8f && at.y >= o.y && at.y < o.y + size.width / 8f
                        }
                        promoting = null
                        selected = null
                        choice?.let { i ->
                            p.moves.firstOrNull { it.promotion == Promotion.Promote(PromotionChoices[i]) }?.let(currentOnMove)
                        }
                        return@detectTapGestures
                    }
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
                        memory.skipSlide = false
                        landed = null
                        if (promoting == null && square != null && piece != null && canSelect(square)) {
                            selected = square
                            returning = null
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
                            when {
                                to != null && to != d.from && play(d.from, to) -> {
                                    memory.skipSlide = true // the piece is already where it was dropped
                                    landed = to
                                }
                                to == d.from -> landed = d.from
                                else -> sendBack(d)
                            }
                        }
                        drag = null
                    },
                    onDragCancel = {
                        drag?.let(::sendBack)
                        drag = null
                    },
                )
            },
    ) {
        val cell = size.width / 8f
        val half = Offset(cell / 2, cell / 2)
        val dragging = drag
        val targets = selected?.let { s -> legalMoves.filter { it.from == s }.map { it.to }.toSet() } ?: emptySet()
        val gap = theme.squareGap * cell
        val corner = CornerRadius(theme.squareCorner * cell)

        fun DrawScope.square(color: UiColor, origin: Offset) =
            drawRoundRect(color, origin + Offset(gap / 2, gap / 2), Size(cell - gap, cell - gap), corner)

        fun DrawScope.piece(piece: Piece, center: Offset, size: Float = 1f) {
            if (size == 1f) theme.pieces.draw(this, piece, center, cell)
            else scale(size, size, pivot = center) { theme.pieces.draw(this, piece, center, cell) }
        }

        val boardShape = Path().apply {
            addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(theme.boardCorner * cell)))
        }
        val originOf = { square: Square -> topLeft(square, cell, perspective) }
        // The effect being played right now, if any: its piece is drawn by the effect instead of the board.
        val time = effectMillis?.toFloat() ?: effectClock.value
        val playing = effect?.takeIf { time < it.millis && position[it.move.to] != null }
        val scene = playing?.let { EffectScene(it.move, cell, originOf) }
        val shaken = if (playing != null && scene != null) playing.shake(scene, time) else Offset.Zero

        fun DrawScope.posed(piece: Piece, pose: PiecePose) = withTransform({
            rotate(pose.rotation, pose.center)
            scale(pose.scaleX, pose.scaleY, pose.center)
        }) { theme.pieces.draw(this, piece, pose.center, cell) }

        clipPath(boardShape) {
            drawRect(theme.background, size = size)
            val zoom = if (playing != null && scene != null) playing.zoom(scene, time) else 1f
            val tilt = if (playing != null && scene != null) playing.tilt(scene, time) else 0f
            withTransform({
                translate(shaken.x, shaken.y)
                rotate(tilt, Offset(size.width / 2, size.height / 2))
                if (scene != null) scale(zoom, zoom, scene.to)
            }) {
            for (rank in 0..7) for (file in 0..7) {
                val square = Square(file, rank)
                val origin = originOf(square)
                square(if ((file + rank) % 2 == 0) theme.darkSquare else theme.lightSquare, origin)
                if (theme.gridLineWidth > 0f) {
                    drawRect(theme.gridLine, origin, Size(cell, cell), style = Stroke(width = theme.gridLineWidth * cell))
                }
                if (theme.squareSheen.alpha > 0f) drawSheen(theme, origin, cell)
                if (square == lastMove?.from || square == lastMove?.to) square(theme.lastMove.faded(lastMoveFade.value), origin)
                if (square == selected) square(theme.selected.faded(selectionFade.value), origin)
                if (theme.showCoordinates) drawCoordinates(textMeasurer, theme, square, origin, cell)
            }
            drawHighlights(theme, annotations, originOf, cell) { appearing[it]?.value ?: 1f }
            if (playing != null && scene != null) with(playing) { floor(scene, time) }
            val checked = checkProgress.value
            if (check != null) drawCheck(theme.check, originOf(check), cell, checked)

            val sliding = if (moveProgress.value < 1f) change.slides.filter { it.to != playing?.move?.to } else emptyList()
            val back = returning
            for (rank in 0..7) for (file in 0..7) {
                val square = Square(file, rank)
                val origin = originOf(square)
                val piece = position[square]
                if (piece != null && square in targets) drawCapture(theme.capture.faded(selectionFade.value), origin, cell)
                if (piece != null && square != playing?.move?.to && square != dragging?.from && square != back?.square &&
                    sliding.none { it.to == square }
                ) {
                    var at = origin + half
                    if (square == check && checked > 0f && checked < 1f) {
                        at += Offset(sin(checked * 8 * PI.toFloat()) * (1 - checked) * cell * 0.09f, 0f)
                    }
                    val settle = if (square == landed) 1f + (animations.liftScale - 1f) * (1f - landProgress.value) else 1f
                    val moved = if (playing != null && scene != null) playing.bystander(scene, square, time) else null
                    if (moved == null) piece(piece, at, settle)
                    else {
                        drawGroundShadow(moved, cell)
                        posed(piece, moved)
                    }
                }
                if (piece == null && square in targets) {
                    with(theme.targetMarker) { draw(theme.legalMove.faded(selectionFade.value), origin, cell) }
                }
            }
            if (playing != null) {
                // The victim waits where it is until the blow lands.
                if (time < playing.impactMillis) for (c in change.captured) piece(c.piece, originOf(c.square) + half)
            } else if (captureProgress.value < 1f && effect == null) {
                val gone = captureProgress.value
                for (c in change.captured) {
                    val center = originOf(c.square) + half
                    fadedLayer(1f - gone) { piece(c.piece, center, 1f - 0.5f * gone) }
                }
            }
            for (s in sliding) {
                piece(s.piece, lerp(originOf(s.from), originOf(s.to), moveProgress.value) + half)
            }
            if (back != null) piece(back.piece, lerp(back.at, originOf(back.square) + half, back.progress.value))
            drawArrows(textMeasurer, theme, annotations, originOf, cell) { appearing[it]?.value ?: 1f }
            drawMarks(textMeasurer, theme, annotations, originOf, cell) { appearing[it]?.value ?: 1f }
            val mover = playing?.let { position[it.move.to] }
            if (playing != null && scene != null && mover != null) {
                with(playing) { shade(scene, time) }
                val pose = playing.pose(scene, time)
                if (time >= playing.impactMillis) {
                    playing.victim(scene, time)?.let { ghost ->
                        for (c in change.captured) fadedLayer(ghost.alpha) { posed(c.piece, ghost.pose) }
                    }
                }
                for (ghost in playing.echoes(scene, time)) fadedLayer(ghost.alpha) { posed(mover, ghost.pose) }
                drawGroundShadow(pose, cell)
                posed(mover, pose)
                with(playing) { front(scene, time) }
                // Labels stay readable above the darkness once the piece is down.
                if (time >= playing.impactMillis) {
                    drawMarks(textMeasurer, theme, annotations, originOf, cell) { appearing[it]?.value ?: 1f }
                }
            }
            if (dragging != null) piece(dragging.piece, dragging.pointer, 1f + (animations.liftScale - 1f) * liftProgress.value)

            promoting?.let { p ->
                val open = FastOutSlowInEasing.transform(unfold.value)
                drawRect(theme.promotionBackdrop.faded(open), size = size)
                // Drawn last to first, so the choices come out from under one another.
                for (i in PromotionChoices.indices.reversed()) {
                    val origin = lerp(originOf(p.to), choiceOrigin(p.to, i, cell, perspective), open)
                    square(theme.promotionCell, origin)
                    piece(Piece(PromotionChoices[i], p.color), origin + half)
                }
            }
            }
        }
    }
}

private fun UiColor.faded(amount: Float) = if (amount >= 1f) this else copy(alpha = alpha * amount.coerceIn(0f, 1f))

/** Draws [block] as one see-through picture. */
private fun DrawScope.fadedLayer(alpha: Float, block: DrawScope.() -> Unit) {
    val canvas = drawContext.canvas
    canvas.saveLayer(Rect(0f, 0f, size.width, size.height), Paint().apply { this.alpha = alpha.coerceIn(0f, 1f) })
    block()
    canvas.restore()
}

/** The soft shadow under a piece in the air: further down and fainter the higher it is. */
private fun DrawScope.drawGroundShadow(pose: PiecePose, cell: Float) {
    if (pose.lift <= 0f) return
    val width = cell * (0.55f + 0.2f * pose.lift)
    val center = pose.center + Offset(0f, cell * (0.35f + 0.8f * pose.lift))
    drawOval(UiColor.Black.copy(alpha = 0.35f - 0.15f * pose.lift), center - Offset(width / 2, width / 8), Size(width, width / 4))
}

/** The tint under a king in check: the whole square, strongest in the middle. It beats twice, then stays. */
private fun DrawScope.drawCheck(color: UiColor, origin: Offset, cell: Float, progress: Float) {
    val beat = if (progress < 1f) abs(sin(progress * 2 * PI.toFloat())) else 0f
    val center = origin + Offset(cell / 2, cell / 2)
    val edge = color.faded(0.45f + 0.35f * beat)
    val brush = Brush.radialGradient(listOf(color, edge), center, cell * 0.7f)
    drawRect(brush, origin, Size(cell, cell))
}

/** Top-left of the [index]-th promotion choice: a column from the promotion square toward the middle of the board. */
private fun choiceOrigin(to: Square, index: Int, cell: Float, perspective: Color): Offset {
    val origin = topLeft(to, cell, perspective)
    val atTop = origin.y < cell / 2
    return Offset(origin.x, if (atTop) index * cell else (7 - index) * cell)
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

/** The glassy light falling on a square from above. */
private fun DrawScope.drawSheen(theme: BoardTheme, origin: Offset, cell: Float) {
    val brush = Brush.verticalGradient(listOf(theme.squareSheen, UiColor.Transparent), origin.y, origin.y + cell)
    drawRect(brush, origin, Size(cell, cell))
}

/** A square the selected piece can capture on: the whole square tinted, under the piece. */
private fun DrawScope.drawCapture(color: UiColor, origin: Offset, cell: Float) {
    drawRect(color, origin, Size(cell, cell))
}

/** Rank numbers in the right-edge squares, file letters in the bottom-edge squares, whichever way the board is turned. */
private fun DrawScope.drawCoordinates(measurer: TextMeasurer, theme: BoardTheme, square: Square, origin: Offset, cell: Float) {
    val column = (origin.x / cell + 0.5f).toInt()
    val row = (origin.y / cell + 0.5f).toInt()
    val onDark = (square.file + square.rank) % 2 == 0
    val style = TextStyle(
        color = if (onDark) theme.coordinatesOnDark else theme.coordinatesOnLight,
        fontSize = (cell * 0.17f).toSp(),
    )
    if (column == 7) {
        val label = measurer.measure("${square.rank + 1}", style)
        drawText(label, topLeft = origin + Offset(cell * 0.93f - label.size.width, cell * 0.05f))
    }
    if (row == 7) {
        val label = measurer.measure("${'A' + square.file}", style)
        drawText(label, topLeft = origin + Offset(cell * 0.07f, cell * 0.95f - label.size.height))
    }
}
