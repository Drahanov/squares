package dev.squares.ui

import androidx.compose.ui.graphics.Color

/**
 * Everything about how the board looks. Defaults are the light blue look, [Dark] is the slate one;
 * tweak with `BoardTheme().copy(...)`.
 *
 * @property squareGap space between squares, as a fraction of a square (0 = a solid board).
 * @property squareCorner corner rounding of each square, as a fraction of a square (0 = sharp).
 * @property legalMove colour of [targetMarker], which marks the free squares the selected piece can go to.
 * @property squareSheen colour fading in from the top of every square, for a glassy look (transparent = flat).
 * @property gridLineWidth thickness of thin lines drawn around every square, as a fraction of a square (0 = none).
 * @property highlight default colour of [BoardAnnotation.Highlight].
 * @property arrow default colour of [BoardAnnotation.Arrow]; [arrowWidth] is its thickness as a fraction of a square.
 * @property animations how long every animation takes, see [BoardAnimations].
 * @property check glow under a king in check.
 * @property capture tint of a square the selected piece can capture on.
 * @property boardCorner corner rounding of the whole board, as a fraction of a square.
 * @property coordinatesOnLight colour of the a-h / 1-8 labels on light squares.
 * @property coordinatesOnDark colour of the labels on dark squares.
 */
public data class BoardTheme(
    val background: Color = Color(0xFFB9CDF2),
    val lightSquare: Color = Color(0xFFC9DAF7),
    val darkSquare: Color = Color(0xFF86A5E0),
    val squareGap: Float = 0f,
    val squareCorner: Float = 0f,
    val boardCorner: Float = 0.2f,
    val squareSheen: Color = Color(0x38FFFFFF),
    val gridLine: Color = Color.Transparent,
    val gridLineWidth: Float = 0f,
    val lastMove: Color = Color(0x993D8BFF),
    val selected: Color = Color(0xF22F7BFF),
    val legalMove: Color = Color(0x662F7BFF),
    val targetMarker: TargetMarker = TargetMarker.Square,
    val capture: Color = Color(0x66CA3431),
    val check: Color = Color(0xB3E5636A),
    val promotionBackdrop: Color = Color(0xCC000000),
    val promotionCell: Color = Color(0xFFE4EDFC),
    val highlight: Color = Color(0x80FF5A4E),
    val arrow: Color = Color(0xE6FFFFFF),
    val arrowWidth: Float = 0.17f,
    val arrowStyle: ArrowStyle = ArrowStyle.Sharp,
    val badgeStyle: BadgeStyle = BadgeStyle.Filled,
    val arrowBadgeStyle: BadgeStyle = BadgeStyle.Chip,
    val badgeFill: Color = Color.White,
    val badgeBorder: Color = Color(0x26000000),
    val animations: BoardAnimations = BoardAnimations(),
    val showCoordinates: Boolean = true,
    val coordinatesOnLight: Color = Color(0xFF6F8CC8),
    val coordinatesOnDark: Color = Color(0xFFDCE8FF),
    val pieces: PieceSet = VectorPieces(
        white = PieceColors(fill = Color(0xFFFFFFFF), fillBottom = Color(0xFFEEEBF6), outline = Color(0xFF3A2946), shadow = Color(0x40142652)),
        black = PieceColors(fill = Color(0xFF584E77), fillBottom = Color(0xFF473E63), outline = Color(0xFF171226), shadow = Color(0x40142652)),
        outline = 0.02f,
    ),
) {
    public companion object {
        /** Flat slate board with white and grey-blue pieces, for dark screens. */
        public val Dark: BoardTheme = BoardTheme(
            background = Color(0xFF2A3042),
            lightSquare = Color(0xFF394055),
            darkSquare = Color(0xFF282E40),
            squareSheen = Color(0x0DFFFFFF),
            lastMove = Color(0x993478F6),
            selected = Color(0xF23478F6),
            arrow = Color(0xB3EDEAFF),
            legalMove = Color(0x30FFFFFF),
            promotionCell = Color(0xFF394055),
            coordinatesOnLight = Color(0xFF8E96AE),
            coordinatesOnDark = Color(0xFF7A829B),
            pieces = VectorPieces(
                white = PieceColors(fill = Color(0xFFFFFFFF), fillBottom = Color(0xFFD9DEE9), outline = Color(0xFF151A28), shadow = Color(0x66000000)),
                black = PieceColors(fill = Color(0xFF99A2BC), fillBottom = Color(0xFF626B86), outline = Color(0xFF151A28), shadow = Color(0x66000000)),
                outline = 0.02f,
            ),
        )
    }
}
