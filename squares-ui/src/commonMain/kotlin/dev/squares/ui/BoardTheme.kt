package dev.squares.ui

import androidx.compose.ui.graphics.Color

/**
 * Everything about how the board looks. Defaults are the Sand look; tweak with `BoardTheme().copy(...)`.
 *
 * @property squareGap space between squares, as a fraction of a square (0 = a solid board).
 * @property squareCorner corner rounding of each square, as a fraction of a square (0 = sharp).
 * @property gridLineWidth thickness of thin lines drawn around every square, as a fraction of a square (0 = none).
 * @property boardCorner corner rounding of the whole board, as a fraction of a square.
 * @property coordinatesOnLight colour of the a-h / 1-8 labels on light squares.
 * @property coordinatesOnDark colour of the labels on dark squares.
 */
public data class BoardTheme(
    val background: Color = Color(0xFFEFEAE2),
    val lightSquare: Color = Color(0xFFEFEAE2),
    val darkSquare: Color = Color(0xFFDDD5C8),
    val squareGap: Float = 0f,
    val squareCorner: Float = 0f,
    val boardCorner: Float = 0.2f,
    val gridLine: Color = Color.Transparent,
    val gridLineWidth: Float = 0f,
    val lastMove: Color = Color(0x8C2D6BFF),
    val selected: Color = Color(0xD92D6BFF),
    val legalMove: Color = Color(0x551C1B1A),
    val promotionBackdrop: Color = Color(0xCC000000),
    val promotionCell: Color = Color(0xFFEFEAE2),
    val showCoordinates: Boolean = true,
    val coordinatesOnLight: Color = Color(0xFFA89F90),
    val coordinatesOnDark: Color = Color(0xFFA89F90),
    val pieces: PieceSet = VectorPieces(
        white = PieceColors(fill = Color(0xFFFFFFFF), outline = Color(0xFF1C1B1A)),
        black = PieceColors(fill = Color(0xFF1C1B1A)),
        outline = 0.025f,
    ),
) {
}
