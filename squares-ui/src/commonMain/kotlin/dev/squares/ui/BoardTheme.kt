package dev.squares.ui

import androidx.compose.ui.graphics.Color

/**
 * Everything about how the board looks. Defaults are [BlackWhite]; tweak with `BoardTheme().copy(...)`.
 *
 * @property squareGap space between squares, as a fraction of a square (0 = a solid board).
 * @property squareCorner corner rounding of each square, as a fraction of a square (0 = sharp).
 * @property gridLineWidth thickness of thin lines drawn around every square, as a fraction of a square (0 = none).
 * @property boardCorner corner rounding of the whole board, as a fraction of a square.
 * @property coordinatesOnLight colour of the a-h / 1-8 labels on light squares.
 * @property coordinatesOnDark colour of the labels on dark squares.
 */
public data class BoardTheme(
    val background: Color = Color(0xFF0E0E10),
    val lightSquare: Color = Color(0xFFEDEDED),
    val darkSquare: Color = Color(0xFF151515),
    val squareGap: Float = 0f,
    val squareCorner: Float = 0f,
    val boardCorner: Float = 0.2f,
    val gridLine: Color = Color.Transparent,
    val gridLineWidth: Float = 0f,
    val lastMove: Color = Color(0xCC2FD6C4),
    val selected: Color = Color(0xCC1FA89A),
    val legalMove: Color = Color(0x80808080),
    val promotionBackdrop: Color = Color(0xCC000000),
    val promotionCell: Color = Color(0xFFEDEDED),
    val showCoordinates: Boolean = true,
    val coordinatesOnLight: Color = Color(0xFF151515),
    val coordinatesOnDark: Color = Color(0xFFEDEDED),
    val pieces: PieceSet = VectorPieces(
        white = PieceColors(fill = Color(0xFFFFFFFF), outline = Color(0xFF000000)),
        black = PieceColors(fill = Color(0xFF1A1A1A), outline = Color(0xFFFFFFFF)),
        outline = 0.03f,
    ),
) {
    public companion object {
        /** Black and white squares, teal highlights, white and black pieces with contrasting outlines. */
        public val BlackWhite: BoardTheme = BoardTheme()

        /** Green and cream board, ivory and navy pieces. */
        public val Classic: BoardTheme = BoardTheme(
            background = Color(0xFF769656),
            lightSquare = Color(0xFFEEEED2),
            darkSquare = Color(0xFF769656),
            boardCorner = 0f,
            lastMove = Color(0x66F6F669),
            selected = Color(0x8814551E),
            legalMove = Color(0x55000000),
            promotionCell = Color(0xFFEDE6D3),
            coordinatesOnLight = Color(0xFF769656),
            coordinatesOnDark = Color(0xFFEEEED2),
            pieces = VectorPieces(
                white = PieceColors(fill = Color(0xFFF0E6C8), outline = Color(0xFF1B1B2E)),
                black = PieceColors(fill = Color(0xFF34344D), outline = Color(0xFF0E0E1A)),
            ),
        )
    }
}
