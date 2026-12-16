package dev.squares.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import dev.squares.model.Piece
import dev.squares.model.PieceType

/** One flat area of a piece; [isLine] areas take the outline colour, the others the fill. */
private class Layer(val isLine: Boolean, val path: Path)

/** A piece built once from [PieceData]: [layers] painted in order, [silhouette] for the shadow. */
private class PieceShape(val silhouette: Path, val layers: List<Layer>, val bounds: Rect)

private fun parse(op: PieceOp) = PathParser().parsePathString(op.d).toPath()

/** Classic pieces are a single fill area. Cut-outs (eye, slits) are real holes, so the board shows through. */
private fun buildClassic(ops: List<PieceOp>): PieceShape {
    var shape = Path()
    for (op in ops) {
        shape = Path.combine(if (op.dark) PathOperation.Difference else PathOperation.Union, shape, parse(op))
    }
    return PieceShape(shape, listOf(Layer(false, shape)), shape.getBounds())
}

/** Playful and cartoon pieces are drawn line art: dark outlines with light areas painted over them. */
private fun buildLineArt(ops: List<PieceOp>): PieceShape {
    val layers = ops.map { Layer(it.dark, parse(it)) }
    val silhouette = Path().apply { layers.filter { it.isLine }.forEach { addPath(it.path) } }
    return PieceShape(silhouette, layers, silhouette.getBounds())
}

private val types = listOf(PieceType.Pawn, PieceType.Knight, PieceType.Bishop, PieceType.Rook, PieceType.Queen, PieceType.King)

private val playful by lazy {
    with(PlayfulPieceData) { types.zip(listOf(pawn, knight, bishop, rook, queen, king).map(::buildLineArt)).toMap() }
}

private val cartoon by lazy {
    with(CartoonPieceData) { types.zip(listOf(pawn, knight, bishop, rook, queen, king).map(::buildLineArt)).toMap() }
}

private val classic by lazy {
    with(ClassicPieceData) { types.zip(listOf(pawn, knight, bishop, rook, queen, king).map(::buildClassic)).toMap() }
}

/** A line-art set shares one scale, so its bases match; this is the height of its tallest piece. */
private fun tallest(set: Map<PieceType, PieceShape>) = set.values.maxOf { it.bounds.height }

/** How tall each classic piece stands in its square, as a fraction of the square. Bigger pieces are taller. */
private fun heightFraction(type: PieceType): Float = when (type) {
    PieceType.Pawn -> 0.60f
    PieceType.Knight -> 0.70f
    PieceType.Bishop -> 0.74f
    PieceType.Rook -> 0.66f
    PieceType.Queen -> 0.80f
    PieceType.King -> 0.84f
}

private const val LineArtHeightFraction = 0.8f // of the tallest line-art piece
private const val LineArtBaseline = 0.9f
private const val MaxWidthFraction = 0.78f
private const val BaselineFraction = 0.89f // where the foot of a piece would sit if all pieces shared one baseline
private const val CenteringFraction = 0.5f  // 0 = all pieces share the baseline, 1 = every piece is centred vertically

private const val ShadowDrop = 0.035f // how far below a piece its shadow falls, as a fraction of a square

/** Draws [piece] standing in the square whose middle is [center]. One shape serves both colours; only the tint changes. */
internal fun DrawScope.drawVectorPiece(
    piece: Piece,
    center: Offset,
    cell: Float,
    style: PieceStyle,
    colors: PieceColors,
    outlineFraction: Float,
) {
    val set = when (style) {
        PieceStyle.Playful -> playful
        PieceStyle.Cartoon -> cartoon
        PieceStyle.Classic -> classic
    }
    val shape = set.getValue(piece.type)
    val bounds = shape.bounds
    val scale = when (style) {
        PieceStyle.Playful, PieceStyle.Cartoon -> cell * LineArtHeightFraction / tallest(set)
        PieceStyle.Classic -> minOf(cell * heightFraction(piece.type) / bounds.height, cell * MaxWidthFraction / bounds.width)
    }
    val left = center.x - bounds.width * scale / 2
    val height = bounds.height * scale
    // Between the shared baseline and a centred piece: short pieces (pawn) rise a little, tall ones stay put.
    val foot = when (style) {
        PieceStyle.Playful, PieceStyle.Cartoon -> LineArtBaseline
        PieceStyle.Classic -> BaselineFraction + (0.5f + height / (2 * cell) - BaselineFraction) * CenteringFraction
    }
    val top = center.y - cell / 2 + cell * foot - height
    val outline = cell * outlineFraction

    withTransform({
        translate(left, top)
        scale(scale, scale, pivot = Offset.Zero)
        translate(-bounds.left, -bounds.top)
    }) {
        if (colors.shadow.alpha > 0f) {
            withTransform({ translate(0f, cell * ShadowDrop / scale) }) { drawPath(shape.silhouette, colors.shadow) }
        }
        // Classic only: the stroke is centred on the edge, so draw it double width under the fill.
        if (style == PieceStyle.Classic && outline > 0f) {
            drawPath(
                shape.silhouette,
                colors.outline,
                style = Stroke(width = 2 * outline / scale, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
        val fill = Brush.verticalGradient(listOf(colors.fill, colors.fillBottom), bounds.top, bounds.bottom)
        for (layer in shape.layers) {
            if (layer.isLine) drawPath(layer.path, colors.outline) else drawPath(layer.path, fill)
        }
    }
}
