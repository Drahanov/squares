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

/** Fill and outline colour of one side's pieces. A transparent [outline] gives a flat look. */
public data class PieceColors(val fill: Color, val outline: Color = Color.Transparent)

/** The built-in drawn pieces, tinted per side. [outline] is the outline thickness as a fraction of a square. */
public data class VectorPieces(
    val white: PieceColors,
    val black: PieceColors,
    val outline: Float = 0.022f,
) : PieceSet {
    override fun draw(scope: DrawScope, piece: Piece, center: Offset, cell: Float) {
        val colors = if (piece.color == Side.White) white else black
        with(scope) { drawVectorPiece(piece, center, cell, colors, outline) }
    }
}
