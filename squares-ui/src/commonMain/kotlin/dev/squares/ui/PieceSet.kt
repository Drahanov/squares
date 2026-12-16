package dev.squares.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import dev.squares.model.Piece
import dev.squares.model.Color as Side

/** How pieces look. Implement this to bring your own: draw [piece] centred in a square of size [cell] at [center]. */
public interface PieceSet {
    public fun draw(scope: DrawScope, piece: Piece, center: Offset, cell: Float)
}

/**
 * Colours of one side's pieces. The fill runs from [fill] at the top to [fillBottom]; a transparent
 * [outline] or [shadow] leaves that part out.
 */
public data class PieceColors(
    val fill: Color,
    val outline: Color = Color.Transparent,
    val fillBottom: Color = fill,
    val shadow: Color = Color.Transparent,
)

/** The shapes of the built-in pieces. */
public enum class PieceStyle {
    /** Short line-art pieces on flat bases. */
    Playful,

    /** Cuter, childlike line art on pill-shaped bases. */
    Cartoon,

    /** Taller, traditional Staunton shapes. */
    Classic,
}

/**
 * The built-in drawn pieces, tinted per side. [outline] is the outline thickness of [PieceStyle.Classic]
 * pieces as a fraction of a square; the other styles have their lines drawn in.
 */
public data class VectorPieces(
    val white: PieceColors,
    val black: PieceColors,
    val outline: Float = 0.022f,
    val style: PieceStyle = PieceStyle.Playful,
) : PieceSet {
    override fun draw(scope: DrawScope, piece: Piece, center: Offset, cell: Float) {
        val colors = if (piece.color == Side.White) white else black
        with(scope) { drawVectorPiece(piece, center, cell, style, colors, outline) }
    }
}
