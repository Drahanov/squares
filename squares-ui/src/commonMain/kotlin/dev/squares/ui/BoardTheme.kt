package dev.squares.ui

import androidx.compose.ui.graphics.Color

/**
 * How the board looks and moves. The default is the light blue look, [Dark] the slate one; tweak with `copy`:
 *
 * ```
 * BoardTheme.Dark.copy(cornerRadius = 0.2f, colors = BoardColors.Dark.copy(selected = Color.Green))
 * ```
 *
 * @property targetMarker how the free squares the selected piece can go to are marked.
 * @property cornerRadius rounding of the board's corners, as a fraction of a square (0 = square corners).
 */
public data class BoardTheme(
    val colors: BoardColors = BoardColors.Light,
    val pieces: PieceSet = LightPieces,
    val annotations: AnnotationStyle = AnnotationStyle(),
    val animations: BoardAnimations = BoardAnimations(),
    val targetMarker: TargetMarker = TargetMarker.Square,
    val showCoordinates: Boolean = true,
    val cornerRadius: Float = 0f,
) {
    public companion object {
        /** For dark screens: a flat slate board with white and grey-blue pieces. */
        public val Dark: BoardTheme = BoardTheme(
            colors = BoardColors.Dark,
            pieces = DarkPieces,
            annotations = AnnotationStyle(arrow = Color(0xB3EDEAFF)),
        )
    }
}

/**
 * The colours of the board itself.
 *
 * @property background shows where the board moves away from its edges, during some effects.
 * @property sheen colour fading in from the top of every square, for a glassy look (transparent = flat).
 * @property legalMove colour given to [BoardTheme.targetMarker].
 * @property capture tint of a square the selected piece can capture on.
 * @property check glow under a king in check.
 */
public data class BoardColors(
    val background: Color,
    val lightSquare: Color,
    val darkSquare: Color,
    val sheen: Color,
    val lastMove: Color,
    val selected: Color,
    val legalMove: Color,
    val capture: Color,
    val check: Color,
    val promotionBackdrop: Color,
    val promotionCell: Color,
    val coordinatesOnLight: Color,
    val coordinatesOnDark: Color,
) {
    public companion object {
        public val Light: BoardColors = BoardColors(
            background = Color(0xFFB9CDF2),
            lightSquare = Color(0xFFC9DAF7),
            darkSquare = Color(0xFF86A5E0),
            sheen = Color(0x38FFFFFF),
            lastMove = Color(0x993D8BFF),
            selected = Color(0xF22F7BFF),
            legalMove = Color(0x662F7BFF),
            capture = Color(0x66CA3431),
            check = Color(0xB3E5636A),
            promotionBackdrop = Color(0xCC000000),
            promotionCell = Color(0xFFE4EDFC),
            coordinatesOnLight = Color(0xFF6F8CC8),
            coordinatesOnDark = Color(0xFFDCE8FF),
        )
        public val Dark: BoardColors = Light.copy(
            background = Color(0xFF2A3042),
            lightSquare = Color(0xFF394055),
            darkSquare = Color(0xFF282E40),
            sheen = Color(0x0DFFFFFF),
            lastMove = Color(0x993478F6),
            selected = Color(0xF23478F6),
            legalMove = Color(0x30FFFFFF),
            promotionCell = Color(0xFF394055),
            coordinatesOnLight = Color(0xFF8E96AE),
            coordinatesOnDark = Color(0xFF7A829B),
        )
    }
}

/**
 * How [BoardAnnotation]s are drawn.
 *
 * @property highlight default colour of [BoardAnnotation.Highlight].
 * @property arrow default colour of [BoardAnnotation.Arrow]; [arrowWidth] is its thickness as a fraction of a square.
 * @property arrowBadgeStyle the look of a badge sitting on an arrow; [badgeStyle] is for badges on squares.
 * @property badgeFill background of [BadgeStyle.Chip], with [badgeBorder] around it.
 */
public data class AnnotationStyle(
    val highlight: Color = Color(0x80FF5A4E),
    val arrow: Color = Color(0xE6FFFFFF),
    val arrowWidth: Float = 0.17f,
    val arrowStyle: ArrowStyle = ArrowStyle.Sharp,
    val badgeStyle: BadgeStyle = BadgeStyle.Filled,
    val arrowBadgeStyle: BadgeStyle = BadgeStyle.Chip,
    val badgeFill: Color = Color.White,
    val badgeBorder: Color = Color(0x26000000),
)

private val LightPieces = VectorPieces(
    white = PieceColors(fill = Color(0xFFFFFFFF), fillBottom = Color(0xFFEEEBF6), outline = Color(0xFF3A2946), shadow = Color(0x40142652)),
    black = PieceColors(fill = Color(0xFF584E77), fillBottom = Color(0xFF473E63), outline = Color(0xFF171226), shadow = Color(0x40142652)),
    outline = 0.02f,
)

private val DarkPieces = VectorPieces(
    white = PieceColors(fill = Color(0xFFFFFFFF), fillBottom = Color(0xFFD9DEE9), outline = Color(0xFF151A28), shadow = Color(0x66000000)),
    black = PieceColors(fill = Color(0xFF99A2BC), fillBottom = Color(0xFF626B86), outline = Color(0xFF151A28), shadow = Color(0x66000000)),
    outline = 0.02f,
)
