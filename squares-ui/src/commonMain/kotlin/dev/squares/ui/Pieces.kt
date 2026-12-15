package dev.squares.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color as UiColor
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import dev.squares.model.Color
import dev.squares.model.Piece
import dev.squares.model.PieceType

/** A piece outline, built once from [PieceData]. Cut-outs (eye, slits) are real holes, so the board shows through. */
private class PieceShape(val path: Path, val bounds: Rect)

private fun build(ops: List<PieceOp>): PieceShape {
    var shape = Path()
    for (op in ops) {
        val part = PathParser().parsePathString(op.d).toPath()
        shape = Path.combine(if (op.cut) PathOperation.Difference else PathOperation.Union, shape, part)
    }
    return PieceShape(shape, shape.getBounds())
}

private val shapes: Map<PieceType, PieceShape> by lazy {
    mapOf(
        PieceType.Pawn to build(PieceData.pawn),
        PieceType.Knight to build(PieceData.knight),
        PieceType.Bishop to build(PieceData.bishop),
        PieceType.Rook to build(PieceData.rook),
        PieceType.Queen to build(PieceData.queen),
        PieceType.King to build(PieceData.king),
    )
}

/** How tall each piece stands in its square, as a fraction of the square. Bigger pieces are taller. */
private fun heightFraction(type: PieceType): Float = when (type) {
    PieceType.Pawn -> 0.60f
    PieceType.Knight -> 0.70f
    PieceType.Bishop -> 0.74f
    PieceType.Rook -> 0.66f
    PieceType.Queen -> 0.80f
    PieceType.King -> 0.84f
}

private const val MaxWidthFraction = 0.78f
private const val BaselineFraction = 0.89f // where the foot of a piece would sit if all pieces shared one baseline
private const val CenteringFraction = 0.5f  // 0 = all pieces share the baseline, 1 = every piece is centred vertically
private const val OutlineFraction = 0.022f // outline thickness, as a fraction of the square

private val WhiteFill = UiColor(0xFFF4F4F2)
private val WhiteOutline = UiColor(0xFF1B1B2E)
private val BlackFill = UiColor(0xFF34344D)
private val BlackOutline = UiColor(0xFF0E0E1A)

/** Draws [piece] standing in the square whose middle is [center]. One shape serves both colours; only the tint changes. */
internal fun DrawScope.drawPiece(piece: Piece, center: Offset, cell: Float) {
    val shape = shapes.getValue(piece.type)
    val bounds = shape.bounds
    val scale = minOf(cell * heightFraction(piece.type) / bounds.height, cell * MaxWidthFraction / bounds.width)
    val left = center.x - bounds.width * scale / 2
    val height = bounds.height * scale
    // Between the shared baseline and a centred piece: short pieces (pawn) rise a little, tall ones stay put.
    val foot = BaselineFraction + (0.5f + height / (2 * cell) - BaselineFraction) * CenteringFraction
    val top = center.y - cell / 2 + cell * foot - height
    val white = piece.color == Color.White
    val outline = cell * OutlineFraction

    withTransform({
        translate(left, top)
        scale(scale, scale, pivot = Offset.Zero)
        translate(-bounds.left, -bounds.top)
    }) {
        // Stroke is centred on the edge: draw it double width under the fill so half of it shows outside.
        drawPath(
            shape.path,
            if (white) WhiteOutline else BlackOutline,
            style = Stroke(width = 2 * outline / scale, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawPath(shape.path, if (white) WhiteFill else BlackFill)
    }
}
