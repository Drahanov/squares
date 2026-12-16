package dev.squares.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color as UiColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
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
import kotlin.math.abs

private val PromotionChoices = listOf(PieceType.Queen, PieceType.Knight, PieceType.Rook, PieceType.Bishop)

/** A piece sliding from [from] to [to] after the position changed. */
private class Slide(val from: Square, val to: Square, val piece: Piece)

/** What the board remembers between positions, for the slide animation. */
private class Memory(var position: Position? = null, var skipSlide: Boolean = false)

private fun distance(a: Square, b: Square) = maxOf(abs(a.file - b.file), abs(a.rank - b.rank))

/** Which pieces moved between [old] and [new]. Empty for big jumps (new game, loaded position). */
private fun findSlides(old: Position, new: Position, lastMove: Move?): List<Slide> {
    val all = (0..7).flatMap { rank -> (0..7).map { file -> Square(file, rank) } }
    val changed = all.filter { old[it] != new[it] }
    if (changed.isEmpty() || changed.size > 4) return emptyList()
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
    return slides
}

private class Drag(val from: Square, val piece: Piece, val pointer: Offset)

/** A pawn reached the last rank on [to]; waiting for the user to pick one of [moves] (one per piece). */
private class Promoting(val to: Square, val color: Color, val moves: List<Move>)

/**
 * A chess board. Give it a [position] and the [legalMoves] to allow; when the user plays one
 * (tap piece, tap target, or drag), [onMove] is called. With no [legalMoves] the board is view-only.
 * The board knows no rules: update [position] yourself after [onMove].
 * When a pawn reaches the last rank the board asks which piece to promote to, right on the board.
 * Pieces slide to their new squares when [position] changes (see [BoardTheme.moveAnimationMillis]).
 * [annotations] draws highlights, arrows and badges on top.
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
    onMove: (Move) -> Unit = {},
) {
    val currentPosition by rememberUpdatedState(position)
    val currentMoves by rememberUpdatedState(legalMoves)
    val currentPerspective by rememberUpdatedState(perspective)
    val currentOnMove by rememberUpdatedState(onMove)
    val textMeasurer = rememberTextMeasurer()
    var selected by remember { mutableStateOf<Square?>(null) }
    var drag by remember { mutableStateOf<Drag?>(null) }
    var promoting by remember { mutableStateOf<Promoting?>(null) }

    val memory = remember { Memory() }
    val slides = remember(position) {
        val old = memory.position
        memory.position = position
        val skip = memory.skipSlide
        memory.skipSlide = false
        if (old == null || skip || theme.moveAnimationMillis <= 0) emptyList() else findSlides(old, position, lastMove)
    }
    val progress = remember(position) { Animatable(if (slides.isEmpty()) 1f else 0f) }

    // A new position (move played, or changed from outside) closes anything half-done and slides the pieces.
    LaunchedEffect(position) {
        selected = null
        promoting = null
        if (slides.isNotEmpty()) progress.animateTo(1f, tween(theme.moveAnimationMillis, easing = FastOutSlowInEasing))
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

    Canvas(
        modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .pointerInput(Unit) {
                detectTapGestures { at ->
                    promoting?.let { p ->
                        val choice = PromotionChoices.indices.firstOrNull { i ->
                            val o = choiceOrigin(p.to, i, size.width / 8f, currentPerspective)
                            at.x >= o.x && at.x < o.x + size.width / 8f && at.y >= o.y && at.y < o.y + size.width / 8f
                        }
                        promoting = null
                        selected = null
                        if (choice == null) memory.skipSlide = false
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
                        if (promoting == null && square != null && piece != null && canSelect(square)) {
                            selected = square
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
                            if (to != null && to != d.from && play(d.from, to)) memory.skipSlide = true // the piece is already where it was dropped
                        }
                        drag = null
                    },
                    onDragCancel = { drag = null },
                )
            },
    ) {
        val cell = size.width / 8f
        val dragging = drag
        val targets = selected?.let { s -> legalMoves.filter { it.from == s }.map { it.to }.toSet() } ?: emptySet()
        val gap = theme.squareGap * cell
        val corner = CornerRadius(theme.squareCorner * cell)

        fun DrawScope.square(color: UiColor, origin: Offset) =
            drawRoundRect(color, origin + Offset(gap / 2, gap / 2), Size(cell - gap, cell - gap), corner)

        val boardShape = Path().apply {
            addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(theme.boardCorner * cell)))
        }
        clipPath(boardShape) {
        drawRect(theme.background, size = size)
        val originOf = { square: Square -> topLeft(square, cell, perspective) }
        for (rank in 0..7) for (file in 0..7) {
            val square = Square(file, rank)
            val origin = originOf(square)
            square(if ((file + rank) % 2 == 0) theme.darkSquare else theme.lightSquare, origin)
            if (theme.gridLineWidth > 0f) {
                drawRect(theme.gridLine, origin, Size(cell, cell), style = Stroke(width = theme.gridLineWidth * cell))
            }
            if (theme.squareSheen.alpha > 0f) drawSheen(theme, origin, cell)
            if (square == lastMove?.from || square == lastMove?.to) square(theme.lastMove, origin)
            if (square == selected) square(theme.selected, origin)
            if (theme.showCoordinates) drawCoordinates(textMeasurer, theme, square, origin, cell)
        }
        drawHighlights(theme, annotations, originOf, cell)
        val sliding = if (progress.value < 1f) slides else emptyList()
        for (rank in 0..7) for (file in 0..7) {
            val square = Square(file, rank)
            val origin = originOf(square)
            val piece = position[square]
            if (piece != null && square in targets) drawCapture(theme, origin, cell)
            if (piece != null && square != dragging?.from && sliding.none { it.to == square }) {
                theme.pieces.draw(this, piece, origin + Offset(cell / 2, cell / 2), cell)
            }
            if (piece == null && square in targets) with(theme.targetMarker) { draw(theme.legalMove, origin, cell) }
        }
        for (s in sliding) {
            val at = lerp(originOf(s.from), originOf(s.to), progress.value)
            theme.pieces.draw(this, s.piece, at + Offset(cell / 2, cell / 2), cell)
        }
        drawArrows(textMeasurer, theme, annotations, originOf, cell)
        drawMarks(textMeasurer, theme, annotations, originOf, cell)
        if (dragging != null) theme.pieces.draw(this, dragging.piece, dragging.pointer, cell * 1.15f)

        promoting?.let { p ->
            drawRect(theme.promotionBackdrop, size = size)
            PromotionChoices.forEachIndexed { i, type ->
                val origin = choiceOrigin(p.to, i, cell, perspective)
                square(theme.promotionCell, origin)
                theme.pieces.draw(this, Piece(type, p.color), origin + Offset(cell / 2, cell / 2), cell)
            }
        }
        }
    }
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
private fun DrawScope.drawCapture(theme: BoardTheme, origin: Offset, cell: Float) {
    drawRect(theme.capture, origin, Size(cell, cell))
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
