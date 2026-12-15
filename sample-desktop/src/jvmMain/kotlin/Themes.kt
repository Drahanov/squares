import androidx.compose.ui.graphics.Color
import dev.squares.ui.BoardTheme
import dev.squares.ui.PieceColors
import dev.squares.ui.VectorPieces

/**
 * Quick theme builder for trying looks. [whiteLine] / [blackLine] = 0 means flat pieces without outline.
 * [highlight] colours the last move and the selection.
 */
private fun look(
    light: Long, dark: Long,
    white: Long, black: Long,
    highlight: Long,
    whiteLine: Long = 0, blackLine: Long = 0,
    grid: Long = 0, gridWidth: Float = 0f,
    background: Long = 0xFF0A0A0C,
    dots: Long = 0x66FFFFFF,
    coordLight: Long = dark, coordDark: Long = light,
    boardCorner: Float = 0.2f,
) = BoardTheme(
    background = Color(background),
    lightSquare = Color(light),
    darkSquare = Color(dark),
    gridLine = Color(grid),
    gridLineWidth = gridWidth,
    boardCorner = boardCorner,
    lastMove = Color(highlight).copy(alpha = 0.55f),
    selected = Color(highlight).copy(alpha = 0.85f),
    legalMove = Color(dots),
    promotionCell = Color(light),
    coordinatesOnLight = Color(coordLight),
    coordinatesOnDark = Color(coordDark),
    pieces = VectorPieces(
        white = PieceColors(Color(white), if (whiteLine == 0L) Color.Transparent else Color(whiteLine)),
        black = PieceColors(Color(black), if (blackLine == 0L) Color.Transparent else Color(blackLine)),
        outline = 0.025f,
    ),
)

val themes: List<Pair<String, BoardTheme>> = listOf(
    // Near-black, barely-there checker, flat pieces, one lime accent.
    "1 Ink" to look(
        light = 0xFF1B1B1F, dark = 0xFF141417, white = 0xFFF4F4F5, black = 0xFF6F6F7A,
        highlight = 0xFFC6FF3D, dots = 0x55C6FF3D, coordLight = 0xFF55555E, coordDark = 0xFF55555E,
    ),
    // No checkerboard at all: one surface and thin grid lines.
    "2 Grid" to look(
        light = 0xFF0F0F12, dark = 0xFF0F0F12, white = 0xFFFFFFFF, black = 0xFF7D7D88,
        highlight = 0xFF3DE0FF, grid = 0xFF2A2A31, gridWidth = 0.012f, dots = 0x663DE0FF,
        coordLight = 0xFF55555E, coordDark = 0xFF55555E,
    ),
    // Light, airy, black and outlined-white pieces, coral accent.
    "3 Paper" to look(
        light = 0xFFF6F6F3, dark = 0xFFE7E7E2, white = 0xFFFFFFFF, black = 0xFF1A1A1A,
        highlight = 0xFFFF5A4E, whiteLine = 0xFF1A1A1A, background = 0xFFF6F6F3, dots = 0x551A1A1A,
        coordLight = 0xFFB0B0A8, coordDark = 0xFFB0B0A8,
    ),
    // Dark navy with neon pieces: cyan vs magenta.
    "4 Neon" to look(
        light = 0xFF121628, dark = 0xFF0C0F1D, white = 0xFF5CF2FF, black = 0xFFFF4FD8,
        highlight = 0xFF7C5CFF, dots = 0x667C5CFF, coordLight = 0xFF3A4066, coordDark = 0xFF3A4066,
    ),
    // Tonal dark grey, white and black pieces with a hairline, amber accent.
    "5 Tonal" to look(
        light = 0xFF34343B, dark = 0xFF26262B, white = 0xFFF2F2F2, black = 0xFF0E0E10,
        highlight = 0xFFFFB020, blackLine = 0xFF6A6A76,
    ),
    // Warm off-white minimal with blue accent.
    "6 Sand" to look(
        light = 0xFFEFEAE2, dark = 0xFFDDD5C8, white = 0xFFFFFFFF, black = 0xFF1C1B1A,
        highlight = 0xFF2D6BFF, whiteLine = 0xFF1C1B1A, background = 0xFFEFEAE2, dots = 0x551C1B1A,
        coordLight = 0xFFA89F90, coordDark = 0xFFA89F90,
    ),
)
